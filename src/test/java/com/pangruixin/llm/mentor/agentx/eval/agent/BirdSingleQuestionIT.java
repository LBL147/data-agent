package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.agentx.ai.core.model.RunnableParams;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.query.BirdSqlVerifier;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.*;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/** Explicit single-question entry point. Only run by selecting this IT. */
class BirdSingleQuestionIT {
    static final Path DATA = Path.of("eval/datasets/bird");
    static final Path BENCHMARK_CONFIG = Path.of("eval/config/benchmark-bird.yaml");
    static final Path S4_CONFIG = Path.of("eval/config/s4-bird.json");
    static final ObjectMapper JSON = new ObjectMapper()
            .setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
            .enable(DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final int MAX_ROUNDS = 8;
    private static final Duration TIMEOUT = Duration.ofSeconds(180);

    @Test
    void runQuestion() throws Exception {
        int id = Integer.parseInt(System.getProperty("bird.question"));
        String mode = System.getProperty("bird.mode");
        Path dir = Path.of("eval/runs", newRunId(id, mode));
        var record = runQuestion(readQuestion(id), mode, dir, EvaluationTargetRegistry::fromEnvironment);
        if (!List.of("submitted", "no_prediction").contains(record.required("status").asText())) {
            throw new IllegalStateException("BIRD attempt " + dir.getFileName() + " failed during "
                    + record.path("phase").asText() + ". See result.json.");
        }
    }

    static String newRunId(int id, String mode) {
        return (mode == null ? "s3" : "s4-" + mode) + "-q" + id + "-" + UUID.randomUUID();
    }

    static ObjectNode runQuestion(JsonNode question, String mode, Path dir,
                                  Supplier<EvaluationTargetRegistry> targets) throws Exception {
        int id = question.required("question_id").asInt();
        String db = question.required("db_id").asText();
        if (mode != null && !List.of("agent", "baseline").contains(mode)) {
            throw new IllegalArgumentException("Expected bird.mode=agent or baseline");
        }
        JsonNode experiment = mode == null ? null : JSON.readTree(S4_CONFIG.toFile());
        boolean baseline = "baseline".equals(mode);
        int maxRounds = experiment == null ? MAX_ROUNDS : experiment.required(mode).required("max_rounds").intValue();
        Duration timeout = experiment == null ? TIMEOUT
                : Duration.ofSeconds(experiment.required("answer_timeout_seconds").longValue());
        String defaultModel = experiment == null ? "deepseek-chat" : experiment.required("model").textValue();
        String model = System.getenv().getOrDefault("BIRD_EVAL_LLM_MODEL", defaultModel);
        if (experiment != null) validateExperiment(experiment, model, defaultModel, baseline, maxRounds, timeout);
        Files.createDirectories(dir.getParent());
        Files.createDirectory(dir);
        String runId = dir.getFileName().toString();
        var record = JSON.createObjectNode().put("run_id", runId).put("question_id", id)
                .put("db_id", db).put("model", model)
                .put("temperature", BirdEvaluationAgentRealModelSmokeTest.TEMPERATURE)
                .put("max_rounds", maxRounds).put("timeout_seconds", timeout.toSeconds())
                .put("status", "blocked").put("phase", "target_preflight")
                .putNull("final_sql").putNull("correct").putNull("error");
        if (experiment != null) {
            record.put("mode", mode).put("experiment_config", S4_CONFIG.toString().replace('\\', '/'))
                    .put("completion_max_tokens_per_request", BirdEvaluationAgentRealModelSmokeTest.COMPLETION_MAX_TOKENS)
                    .put("http_response_timeout_seconds", BirdEvaluationAgentRealModelSmokeTest.HTTP_TIMEOUT.toSeconds())
                    .putNull("answer_duration_ms");
        }
        record.putArray("events");
        StringBuilder lastReply = new StringBuilder();
        long start = System.nanoTime();
        try {
            var config = new BenchmarkBirdConfigLoader().load(BENCHMARK_CONFIG);
            var registry = targets.get();
            var context = EvaluationExecutionContext.of(registry.requireByDbId(db));
            var snapshot = loadSnapshot(context);
            String dataRevision = context.target().schema().dataRevision();
            record.put("data_revision", dataRevision);
            if (experiment != null && !dataRevision.equals(experiment.required("data_revision").textValue())) {
                throw new IllegalStateException("Configured target does not match the S4 data revision");
            }
            try (var manager = new EvaluationDataSourceManager(registry)) {
                var source = manager.acquire(context);
                try (var conn = source.getConnection(); var stmt = conn.createStatement();
                     var rows = stmt.executeQuery("SELECT DATABASE(), SUBSTRING_INDEX(CURRENT_USER(), '@', 1)")) {
                    if (!rows.next() || !db.equals(rows.getString(1)) || !"bird_ro".equals(rows.getString(2))) {
                        throw new IllegalStateException("Unexpected database or account");
                    }
                }
                record.put("db_preflight", "passed");
                record.put("phase", "model_setup");
                var key = System.getenv("BIRD_EVAL_LLM_API_KEY");
                if (key == null || key.isBlank()) key = System.getenv("DEEPSEEK_API_KEY");
                if (key == null || key.isBlank()) throw new IllegalStateException("Missing DeepSeek API key");
                var chat = BirdEvaluationAgentRealModelSmokeTest.deepSeekChatModel(key,
                        System.getenv().getOrDefault("BIRD_EVAL_LLM_BASE_URL", "https://api.deepseek.com"), model);
                String text = question.required("question").asText();
                String evidence = question.required("evidence").asText();
                var input = JSON.createObjectNode();
                var tools = input.putArray("tools");
                ReactAgent agent = null;
                if (baseline) {
                    input.put("system", BirdEvaluationAgentFactory.buildPrompt(config, snapshot, text, evidence).text())
                            .put("user", BirdPromptBuilder.BASELINE_SUBMIT_SQL_REQUEST);
                } else {
                    var precheck = new ExplainPrecheckService(source);
                    ReflectionTestUtils.setField(precheck, "timeoutSeconds", 5);
                    ReflectionTestUtils.setField(precheck, "maxEstimatedRows", 100_000L);
                    var runner = new ReadOnlyQueryRunner(source);
                    ReflectionTestUtils.setField(runner, "timeoutSeconds", 30);
                    ReflectionTestUtils.setField(runner, "maxRows", config.sqlPolicy().limit().probeMaxRows());
                    agent = BirdEvaluationAgentFactory.create(config, snapshot, chat, manager, precheck,
                            runner, text, evidence, maxRounds);
                    input.put("system", agent.getInstructions()).put("user", BirdPromptBuilder.SUBMIT_SQL_REQUEST);
                    agent.getTools().forEach(tool -> {
                        var def = tool.getToolDefinition();
                        tools.addObject().put("name", def.name()).put("description", def.description())
                                .put("input_schema", def.inputSchema());
                    });
                }
                save(dir.resolve("input.json"), input);
                record.put("phase", "model_stream").put("status", "failed");
                long answerStart = System.nanoTime();
                try {
                    if (baseline) {
                        streamBaseline(chat, input, timeout, lastReply);
                    } else {
                        streamAgent(agent, timeout, record, lastReply);
                    }
                } finally {
                    if (experiment != null) {
                        record.put("answer_duration_ms", Duration.ofNanos(System.nanoTime() - answerStart).toMillis());
                    }
                }
                String sql = submittedSql(lastReply.toString());
                if (sql == null) {
                    record.put("status", "no_prediction").put("error", "Missing or invalid final_sql submission");
                } else {
                    record.put("status", "submitted").put("final_sql", sql);
                }
            }
        } catch (Exception e) {
            Throwable cause = reactor.core.Exceptions.unwrap(e);
            if (isTimeout(cause)) record.put("status", "timeout");
            String detail = cause instanceof IllegalStateException ? cause.getMessage() : cause.getClass().getSimpleName();
            record.put("error", detail);
        } finally {
            record.put("model_response", lastReply.toString())
                    .put("duration_ms", Duration.ofNanos(System.nanoTime() - start).toMillis());
            save(dir.resolve("result.json"), record);
            System.out.println("BIRD_RESULT=" + dir.resolve("result.json") + " " + record.path("status").asText());
        }
        return record;
    }

    private static boolean isTimeout(Throwable cause) {
        for (Throwable current = cause; current != null; current = current.getCause()) {
            if (current instanceof TimeoutException || current instanceof java.net.SocketTimeoutException
                    || current instanceof io.netty.handler.timeout.ReadTimeoutException) return true;
        }
        return false;
    }

    private static void validateExperiment(JsonNode experiment, String model, String expectedModel,
                                           boolean baseline, int maxRounds, Duration timeout) {
        if (!expectedModel.equals(model)) {
            throw new IllegalArgumentException("BIRD_EVAL_LLM_MODEL must match the S4 configuration");
        }
        if (!DATA.resolve("subset-20.jsonl").equals(Path.of(experiment.required("dataset").textValue()))
                || !BENCHMARK_CONFIG.equals(Path.of(experiment.required("prompt_config").textValue()))
                || !BirdSqlVerifier.COMPARATOR.equals(experiment.required("comparator").textValue())
                || BirdSqlVerifier.QUERY_TIMEOUT_SECONDS != experiment.required("verification_timeout_seconds_per_query").intValue()
                || BirdEvaluationAgentRealModelSmokeTest.TEMPERATURE != experiment.required("temperature").doubleValue()
                || BirdEvaluationAgentRealModelSmokeTest.COMPLETION_MAX_TOKENS != experiment.required("completion_max_tokens_per_request").intValue()
                || (baseline && maxRounds != 1) || timeout.isNegative() || timeout.isZero()) {
            throw new IllegalArgumentException("S4 configuration does not match the runner");
        }
    }

    static void streamBaseline(ChatModel chat, ObjectNode input, Duration timeout, StringBuilder reply) {
        var prompt = new Prompt(List.of(new SystemMessage(input.required("system").textValue()),
                new UserMessage(input.required("user").textValue())));
        for (var response : withinAnswerTime(chat.stream(prompt), timeout).toIterable()) {
            var generation = response.getResult();
            if (generation != null && generation.getOutput().getText() != null) {
                reply.append(generation.getOutput().getText());
            }
        }
    }

    private static void streamAgent(ReactAgent agent, Duration timeout, ObjectNode record, StringBuilder reply) {
        var events = record.withArray("events");
        var stream = agent.streamForResult(BirdPromptBuilder.SUBMIT_SQL_REQUEST, RunnableParams.empty());
        // Consume events in stream order. Each tool turn ends the preceding answer draft.
        for (var event : withinAnswerTime(stream, timeout).toIterable()) {
            if (event instanceof AgentStreamEvent.Text text) {
                reply.append(text.content());
            } else if (event instanceof AgentStreamEvent.ToolStart tool) {
                if (!reply.isEmpty()) {
                    events.addObject().put("type", "model_text").put("text", reply.toString());
                    reply.setLength(0);
                }
                events.addObject().put("type", "tool_start").put("name", tool.toolName())
                        .put("id", tool.toolCallId()).put("arguments", tool.arguments());
            } else if (event instanceof AgentStreamEvent.ToolEnd tool) {
                events.addObject().put("type", "tool_end").put("name", tool.toolName())
                        .put("id", tool.toolCallId()).put("result", tool.result());
            } else if (event instanceof AgentStreamEvent.Error failure) {
                throw new IllegalStateException("Agent error: " + failure.code());
            } else if (event instanceof AgentStreamEvent.Complete complete) {
                record.put("prompt_tokens", complete.totalPromptTokens())
                        .put("completion_tokens", complete.totalCompletionTokens());
            }
        }
        if (!record.has("completion_tokens")) throw new IllegalStateException("Missing completion event");
    }

    private static <T> Flux<T> withinAnswerTime(Flux<T> stream, Duration timeout) {
        return stream.takeUntilOther(Mono.delay(timeout)
                .flatMap(ignored -> Mono.error(new TimeoutException("total timeout"))));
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

    static void save(Path file, JsonNode data) throws Exception {
        writeAtomically(file, JSON.writerWithDefaultPrettyPrinter().writeValueAsString(data));
    }

    static void writeAtomically(Path file, String content) throws Exception {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temp, content);
        Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
    }
}
