package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.model.AgentStreamEvent;
import com.agentx.ai.core.model.RunnableParams;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.*;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeoutException;

/** Explicit single-question entry point. Only run by selecting this IT. */
class BirdSingleQuestionIT {
    static final Path DATA = Path.of("eval/datasets/bird");
    static final ObjectMapper JSON = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final int MAX_ROUNDS = 8;
    private static final Duration TIMEOUT = Duration.ofSeconds(180);

    @Test
    void runQuestion() throws Exception {
        int id = Integer.parseInt(System.getProperty("bird.question"));
        JsonNode question = readQuestion(id);
        String db = question.required("db_id").asText();
        String runId = "s3-q" + id + "-" + UUID.randomUUID();
        Path dir = Files.createDirectories(Path.of("eval/runs", runId));
        String model = System.getenv().getOrDefault("BIRD_EVAL_LLM_MODEL", "deepseek-chat");
        var record = JSON.createObjectNode().put("run_id", runId).put("question_id", id)
                .put("db_id", db).put("model", model).put("temperature", 0.0)
                .put("max_rounds", MAX_ROUNDS).put("timeout_seconds", TIMEOUT.toSeconds())
                .put("status", "blocked").put("phase", "target_preflight")
                .putNull("final_sql").putNull("correct").putNull("error");
        var events = record.putArray("events");
        StringBuilder lastReply = new StringBuilder();
        long start = System.nanoTime();
        try {
            var config = new BenchmarkBirdConfigLoader().load(Path.of("eval/config/benchmark-bird.yaml"));
            var registry = EvaluationTargetRegistry.fromEnvironment();
            var context = EvaluationExecutionContext.of(registry.requireByDbId(db));
            var snapshot = loadSnapshot(context);
            record.put("data_revision", context.target().schema().dataRevision());
            try (var manager = new EvaluationDataSourceManager(registry)) {
                var source = manager.acquire(context);
                try (var conn = source.getConnection(); var stmt = conn.createStatement();
                     var rows = stmt.executeQuery("SELECT DATABASE(), SUBSTRING_INDEX(CURRENT_USER(), '@', 1)")) {
                    if (!rows.next() || !db.equals(rows.getString(1)) || !"bird_ro".equals(rows.getString(2))) {
                        throw new IllegalStateException("Unexpected database or account");
                    }
                }
                record.put("db_preflight", "passed");
                var precheck = new ExplainPrecheckService(source);
                ReflectionTestUtils.setField(precheck, "timeoutSeconds", 5);
                ReflectionTestUtils.setField(precheck, "maxEstimatedRows", 100_000L);
                var runner = new ReadOnlyQueryRunner(source);
                ReflectionTestUtils.setField(runner, "timeoutSeconds", 30);
                ReflectionTestUtils.setField(runner, "maxRows", config.sqlPolicy().limit().probeMaxRows());
                record.put("phase", "model_setup");
                var key = System.getenv("BIRD_EVAL_LLM_API_KEY");
                if (key == null || key.isBlank()) key = System.getenv("DEEPSEEK_API_KEY");
                if (key == null || key.isBlank()) throw new IllegalStateException("Missing DeepSeek API key");
                var chat = BirdEvaluationAgentRealModelSmokeTest.deepSeekChatModel(key,
                        System.getenv().getOrDefault("BIRD_EVAL_LLM_BASE_URL", "https://api.deepseek.com"), model);
                var agent = BirdEvaluationAgentFactory.create(config, snapshot, chat, manager, precheck,
                        runner, question.required("question").asText(), question.required("evidence").asText(), MAX_ROUNDS);
                var input = JSON.createObjectNode().put("system", agent.getInstructions())
                        .put("user", BirdPromptBuilder.SUBMIT_SQL_REQUEST);
                var tools = input.putArray("tools");
                agent.getTools().forEach(tool -> {
                    var def = tool.getToolDefinition();
                    tools.addObject().put("name", def.name()).put("description", def.description())
                            .put("input_schema", def.inputSchema());
                });
                save(dir.resolve("input.json"), input);
                record.put("phase", "model_stream").put("status", "failed");
                // Consume events in stream order. Each tool turn ends the preceding answer draft.
                for (var event : agent.streamForResult(BirdPromptBuilder.SUBMIT_SQL_REQUEST, RunnableParams.empty())
                        .takeUntilOther(reactor.core.publisher.Mono.delay(TIMEOUT)
                                .flatMap(t -> reactor.core.publisher.Mono.error(new TimeoutException("total timeout"))))
                        .toIterable()) {
                    if (event instanceof AgentStreamEvent.Text t) {
                        lastReply.append(t.content());
                    } else if (event instanceof AgentStreamEvent.ToolStart t) {
                        if (!lastReply.isEmpty()) {
                            events.addObject().put("type", "model_text").put("text", lastReply.toString());
                            lastReply.setLength(0);
                        }
                        events.addObject().put("type", "tool_start").put("name", t.toolName())
                                .put("id", t.toolCallId()).put("arguments", t.arguments());
                    } else if (event instanceof AgentStreamEvent.ToolEnd t) {
                        events.addObject().put("type", "tool_end").put("name", t.toolName())
                                .put("id", t.toolCallId()).put("result", t.result());
                    } else if (event instanceof AgentStreamEvent.Error e) {
                        throw new IllegalStateException("Agent error: " + e.code());
                    } else if (event instanceof AgentStreamEvent.Complete c) {
                        record.put("prompt_tokens", c.totalPromptTokens())
                                .put("completion_tokens", c.totalCompletionTokens());
                    }
                }
                if (!record.has("completion_tokens")) throw new IllegalStateException("Missing completion event");
                String sql = submittedSql(lastReply.toString());
                if (sql == null) {
                    record.put("status", "no_prediction").put("error", "Missing or invalid final_sql submission");
                } else {
                    record.put("status", "submitted").put("final_sql", sql);
                }
            }
        } catch (Exception e) {
            Throwable cause = reactor.core.Exceptions.unwrap(e);
            if (cause instanceof TimeoutException) record.put("status", "timeout");
            String detail = cause instanceof IllegalStateException ? cause.getMessage() : cause.getClass().getSimpleName();
            record.put("error", detail);
            throw new IllegalStateException("BIRD attempt " + runId + " failed during "
                    + record.path("phase").asText() + ". See result.json.");
        } finally {
            record.put("model_response", lastReply.toString())
                    .put("duration_ms", Duration.ofNanos(System.nanoTime() - start).toMillis());
            save(dir.resolve("result.json"), record);
            System.out.println("BIRD_RESULT=" + dir.resolve("result.json") + " " + record.path("status").asText());
        }
    }

    static JsonNode readQuestion(int id) throws Exception {
        for (String line : Files.readAllLines(DATA.resolve("subset-20.jsonl"))) {
            var item = JSON.readTree(line);
            if (item.required("question_id").asInt() == id) return item;
        }
        throw new IllegalArgumentException("Unknown question ID " + id);
    }

    static EvaluationSchemaSnapshot loadSnapshot(EvaluationExecutionContext context) throws Exception {
        var file = DATA.resolve("exports/" + context.dbId() + ".snapshot.json");
        var node = JSON.readTree(file.toFile());
        return new EvaluationSchemaSnapshot(context, JSON.treeToValue(node.required("schema"), Mschema.class),
                node.required("schema_hash").asText(), node.required("artifact_policy").asText());
    }

    static String submittedSql(String reply) {
        try {
            var node = JSON.readTree(reply);
            if (node == null || !node.isObject() || node.size() != 1) return null;
            var sql = node.path("final_sql");
            return sql.isTextual() && !sql.textValue().isBlank() ? sql.textValue() : null;
        } catch (JsonProcessingException e) {
            return null;
        }
    }

    private static void save(Path file, ObjectNode data) throws Exception {
        JSON.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), data);
    }
}
