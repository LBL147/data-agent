package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.exception.AgentErrorCode;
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
import com.pangruixin.llm.mentor.agentx.service.JdbcExecution;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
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
        boolean s9 = Boolean.getBoolean("bird.s9");
        String resumeFrom = System.getProperty("bird.resumeFrom");
        if (s9 && mode != null && !"agent".equals(mode)) throw new IllegalArgumentException("S9 requires agent mode");
        if (!s9 && resumeFrom != null) throw new IllegalArgumentException("S9 is required for recovery");
        Path dir = s9 ? Path.of("eval/runs/s9", "s9-agent-q" + id + "-" + UUID.randomUUID())
                : Path.of("eval/runs", newRunId(id, mode));
        var record = s9 ? runS9Question(id, dir, EvaluationTargetRegistry::fromEnvironment,
                resumeFrom == null ? null : Path.of(resumeFrom))
                : runQuestion(readQuestion(id), mode, dir, EvaluationTargetRegistry::fromEnvironment);
        if (!List.of("submitted", "no_prediction").contains(record.required("status").asText())
                && !(s9 && record.hasNonNull("stop_reason") && !"run_failed".equals(record.path("stop_reason").asText()))) {
            throw new IllegalStateException("BIRD attempt " + dir.getFileName() + " failed during "
                    + record.path("phase").asText() + ". See result.json.");
        }
    }

    static String newRunId(int id, String mode) {
        return (mode == null ? "s3" : "s4-" + mode) + "-q" + id + "-" + UUID.randomUUID();
    }

    static ObjectNode runQuestion(JsonNode question, String mode, Path dir,
                                  Supplier<EvaluationTargetRegistry> targets) throws Exception {
        return runQuestion(() -> question, mode, dir, targets, null, JSON.createObjectNode());
    }

    static ObjectNode runS9Question(int id, Path dir, Supplier<EvaluationTargetRegistry> targets,
                                    Path resumeFrom) throws Exception {
        var budget = new BirdRunBudget(dir.getFileName().toString());
        budget.arm();
        var record = JSON.createObjectNode().put("evaluation", "s9").put("question_id", id);
        return runQuestion(() -> {
            if (resumeFrom != null) {
                var prior = JSON.readTree(resumeFrom.toFile());
                if (!"s9".equals(prior.path("evaluation").asText())
                        || prior.path("question_id").asInt(-1) != id || !prior.hasNonNull("run_id")) {
                    throw new IllegalArgumentException("Recovery must reference an S9 result for the same question");
                }
                record.put("resumed_from_run_id", prior.required("run_id").asText());
                record.put("resumed_from_result", resumeFrom.toString().replace('\\', '/'));
            }
            return readQuestion(id);
        }, "agent", dir, targets, budget, record);
    }

    private static ObjectNode runQuestion(Callable<JsonNode> loadQuestion, String mode, Path dir,
                                          Supplier<EvaluationTargetRegistry> targets, BirdRunBudget budget,
                                          ObjectNode record) throws Exception {
        if (mode != null && !List.of("agent", "baseline").contains(mode)) {
            throw new IllegalArgumentException("Expected bird.mode=agent or baseline");
        }
        Files.createDirectories(dir.getParent());
        Files.createDirectory(dir);
        String runId = dir.getFileName().toString();
        record.put("run_id", runId).put("status", "blocked").put("phase", "target_preflight")
                .putNull("final_sql").putNull("correct").putNull("error");
        record.putArray("events");
        StringBuilder lastReply = new StringBuilder();
        long start = System.nanoTime();
        EvaluationDataSourceManager manager = null;
        try {
            JsonNode question = loadQuestion.call();
            int id = question.required("question_id").asInt();
            String db = question.required("db_id").asText();
            JsonNode experiment = mode == null ? null : JSON.readTree(S4_CONFIG.toFile());
            boolean baseline = "baseline".equals(mode);
            int maxRounds = budget != null ? budget.limits().maxRounds()
                    : experiment == null ? MAX_ROUNDS : experiment.required(mode).required("max_rounds").intValue();
            Duration timeout = budget != null ? budget.limits().question() : experiment == null ? TIMEOUT
                    : Duration.ofSeconds(experiment.required("answer_timeout_seconds").longValue());
            String defaultModel = experiment == null ? "deepseek-chat" : experiment.required("model").textValue();
            String model = System.getenv().getOrDefault("BIRD_EVAL_LLM_MODEL", defaultModel);
            if (experiment != null) validateExperiment(experiment, model, defaultModel, baseline, maxRounds, timeout);
            record.put("question_id", id).put("db_id", db).put("model", model)
                    .put("temperature", BirdEvaluationAgentRealModelSmokeTest.TEMPERATURE)
                    .put("max_rounds", maxRounds).put("timeout_seconds", timeout.toSeconds());
            if (experiment != null) {
                record.put("mode", mode).put("experiment_config", S4_CONFIG.toString().replace('\\', '/'))
                        .put("completion_max_tokens_per_request", BirdEvaluationAgentRealModelSmokeTest.COMPLETION_MAX_TOKENS)
                        .put("http_response_timeout_seconds", BirdEvaluationAgentRealModelSmokeTest.HTTP_TIMEOUT.toSeconds())
                        .putNull("answer_duration_ms");
            }
            start = System.nanoTime();
            var config = new BenchmarkBirdConfigLoader().load(BENCHMARK_CONFIG);
            var registry = targets.get();
            var context = EvaluationExecutionContext.of(registry.requireByDbId(db));
            var snapshot = loadSnapshot(context);
            String dataRevision = context.target().schema().dataRevision();
            record.put("data_revision", dataRevision);
            if (experiment != null && !dataRevision.equals(experiment.required("data_revision").textValue())) {
                throw new IllegalStateException("Configured target does not match the S4 data revision");
            }
            if (budget != null) budget.remaining("target_pool", runId);
            manager = budget == null ? new EvaluationDataSourceManager(registry)
                    : EvaluationDataSourceManager.forBudgetedRun(registry);
            var source = manager.acquire(context);
            preflight(source, db, budget, runId);
            record.put("db_preflight", "passed").put("phase", "model_setup");
            var key = System.getenv("BIRD_EVAL_LLM_API_KEY");
            if (key == null || key.isBlank()) key = System.getenv("DEEPSEEK_API_KEY");
            if (key == null || key.isBlank()) throw new IllegalStateException("Missing DeepSeek API key");
            String baseUrl = System.getenv().getOrDefault("BIRD_EVAL_LLM_BASE_URL", "https://api.deepseek.com");
            var chat = budget == null ? BirdEvaluationAgentRealModelSmokeTest.deepSeekChatModel(key, baseUrl, model)
                    : BirdEvaluationAgentRealModelSmokeTest.deepSeekChatModel(key, baseUrl, model, budget);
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
                        runner, text, evidence, maxRounds, budget);
                input.put("system", agent.getInstructions()).put("user", BirdPromptBuilder.SUBMIT_SQL_REQUEST);
                agent.getTools().forEach(tool -> {
                    var def = tool.getToolDefinition();
                    tools.addObject().put("name", def.name()).put("description", def.description())
                            .put("input_schema", def.inputSchema());
                });
            }
            saveArtifact(dir.resolve("input.json"), input, budget, runId);
            record.put("phase", "model_stream").put("status", "failed");
            long answerStart = System.nanoTime();
            try {
                if (baseline) streamBaseline(chat, input, timeout, lastReply);
                else streamAgent(agent, timeout, record, lastReply, budget);
            } finally {
                if (experiment != null) {
                    record.put("answer_duration_ms", Duration.ofNanos(System.nanoTime() - answerStart).toMillis());
                }
            }
            String sql = submittedSql(lastReply.toString());
            String status = sql == null ? "no_prediction" : "submitted";
            if (budget != null) budget.complete(status);
            record.put("status", status);
            if (sql == null) record.put("error", "Missing or invalid final_sql submission");
            else record.put("final_sql", sql);
        } catch (Exception e) {
            Throwable cause = reactor.core.Exceptions.unwrap(e);
            String detail = cause instanceof IllegalStateException ? cause.getMessage() : cause.getClass().getSimpleName();
            if (isTimeout(cause)) record.put("status", "timeout");
            record.put("error", detail);
            if (budget != null) {
                var stopped = budget.stop(BirdRunBudget.Reason.RUN_FAILED, runId);
                switch (stopped.reason()) {
                    case QUESTION_TIMEOUT, MODEL_TIMEOUT, MODEL_READ_TIMEOUT, SQL_TIMEOUT -> record.put("status", "timeout");
                    case MODEL_CALLS_EXHAUSTED, MODEL_RETRIES_EXHAUSTED, JDBC_TIME_INSUFFICIENT, REPEATED_SQL_ERROR ->
                            record.put("status", "stopped");
                    default -> { }
                }
                if (stopped.reason() != BirdRunBudget.Reason.RUN_FAILED) record.put("error", stopped.reason().code());
            }
        } finally {
            try {
                if (budget != null) {
                    long writeStart = System.nanoTime();
                    budget.writeTrace(dir.resolve("trace.jsonl"));
                    budget.record("artifact_write", runId, Map.of("file", "trace.jsonl", "duration_ns", System.nanoTime() - writeStart));
                }
            } finally {
                closePool(manager, budget, record, runId);
            }
            record.put("model_response", lastReply.toString())
                    .put("duration_ms", Duration.ofNanos(System.nanoTime() - start).toMillis());
            if (budget != null) addBudgetEvidence(record, budget);
            saveArtifact(dir.resolve("result.json"), record, budget, runId);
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

    private static void preflight(DataSource source, String db, BirdRunBudget budget, String runId) throws SQLException {
        String sql = "SELECT DATABASE(), SUBSTRING_INDEX(CURRENT_USER(), '@', 1)";
        if (budget == null) {
            try (var connection = source.getConnection(); var statement = connection.createStatement();
                 var rows = statement.executeQuery(sql)) {
                validateAccount(rows, db);
            }
            return;
        }
        var execution = new BirdJdbcExecution(budget, runId);
        var scope = JdbcExecution.Scope.PREFLIGHT;
        try (var connection = execution.connect(source, scope, 0);
             var statement = execution.track(connection.value().createStatement(), Statement::close,
                     JdbcExecution.Resource.STATEMENT, scope, 0);
             var rows = execution.query(statement.value(), sql, 5, 0, scope, 0)) {
            execution.read(scope, 0, () -> {
                validateAccount(rows.value(), db);
                return null;
            });
        } catch (SQLException e) {
            execution.failure(scope, 0, e, false);
            throw e;
        }
    }

    private static void validateAccount(ResultSet rows, String db) throws SQLException {
        if (!rows.next() || !db.equals(rows.getString(1)) || !"bird_ro".equals(rows.getString(2))) {
            throw new IllegalStateException("Unexpected database or account");
        }
    }

    private static void closePool(EvaluationDataSourceManager manager, BirdRunBudget budget, ObjectNode record, String runId) {
        if (manager == null) return;
        long start = System.nanoTime();
        try {
            manager.close();
            if (budget != null) budget.record("jdbc_pool_cleanup", runId,
                    Map.of("status", "closed", "duration_ns", System.nanoTime() - start));
        } catch (RuntimeException e) {
            if (budget == null) {
                if (!record.hasNonNull("error")) record.put("error", e.getClass().getSimpleName());
            } else {
                record.put("cleanup_error", e.getClass().getSimpleName());
                budget.record("jdbc_pool_cleanup", runId, Map.of("status", "close_failed",
                        "exception", e.getClass().getSimpleName(), "duration_ns", System.nanoTime() - start));
            }
        }
    }

    private static void addBudgetEvidence(ObjectNode record, BirdRunBudget budget) {
        record.put("started_at", budget.startedAt()).put("ended_at", budget.endedAt())
                .put("duration_ms", Duration.ofNanos(budget.durationNanos()).toMillis())
                .put("duration_ns", budget.durationNanos())
                .put("cleanup_observed_ms", Duration.ofNanos(budget.cleanupNanos()).toMillis())
                .put("trace_ref", "trace.jsonl").put("remote_status", "unknown");
        var active = budget.activeActivities();
        record.set("active_at_cleanup_snapshot", JSON.valueToTree(active));
        record.put("local_cleanup_status", active.isEmpty() && !record.hasNonNull("cleanup_error")
                ? "observed_work_ended" : "unconfirmed");
        record.putObject("budget").put("question_seconds", budget.limits().question().toSeconds())
                .put("framework_rounds", budget.limits().maxRounds()).put("model_calls", budget.limits().modelCalls())
                .put("model_request_seconds", budget.limits().modelRequest().toSeconds())
                .put("consecutive_sql_errors", budget.limits().consecutiveErrors());
        var counts = budget.counts();
        var events = budget.events();
        record.putObject("counts")
                .put("framework_rounds", events.stream().filter(row -> "framework_round".equals(row.get("event"))).count())
                .put("model_calls", counts.getOrDefault("model_call", 0))
                .put("http_send_starts", counts.getOrDefault("http_send", 0))
                .put("http_sends_observed", counts.getOrDefault("http_sent", 0))
                .put("tool_calls", counts.getOrDefault("tool", 0))
                .put("sql_calls", events.stream().filter(row -> "tool_start".equals(row.get("event"))
                        && "executeSql".equals(row.get("name"))).count())
                .put("jdbc_attempts", counts.getOrDefault("jdbc_attempt", 0))
                .put("jdbc_retries", events.stream().filter(row -> "jdbc_attempt_start".equals(row.get("event"))
                        && row.get("attempt") instanceof Integer number && number > 1).count());
        var stopped = budget.stopped();
        record.put("stop_reason", stopped == null ? null : stopped.reason().code());
        record.put("stop_call_id", stopped == null ? null : stopped.callId());
    }

    private static void saveArtifact(Path path, JsonNode value, BirdRunBudget budget, String runId) throws Exception {
        long writeStart = System.nanoTime();
        save(path, value);
        if (budget != null) budget.record("artifact_write", runId,
                Map.of("file", path.getFileName().toString(), "duration_ns", System.nanoTime() - writeStart));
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

    private static void streamAgent(ReactAgent agent, Duration timeout, ObjectNode record, StringBuilder reply,
                                    BirdRunBudget budget) {
        var events = record.withArray("events");
        Flux<AgentStreamEvent> stream = budget == null ? withinAnswerTime(
                agent.streamForResult(BirdPromptBuilder.SUBMIT_SQL_REQUEST, RunnableParams.empty()), timeout)
                : budgetedAgentStream(agent, record.required("run_id").asText(), budget);
        AgentStreamEvent.Error lastError = null;
        // Consume events in stream order. Each tool turn ends the preceding answer draft.
        for (var event : stream.toIterable()) {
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
                if (budget == null) throw new IllegalStateException("Agent error: " + failure.code());
                // AgentX reports an error before either scheduling a retry or completing the event stream.
                lastError = failure;
                events.addObject().put("type", "agent_error").put("code", failure.code().name())
                        .put("message", failure.message()).put("detail", failure.detail());
                if (failure.code() == AgentErrorCode.LLM_CALL_FAILED && !reply.isEmpty()) {
                    events.addObject().put("type", "interrupted_model_text").put("text", reply.toString());
                    reply.setLength(0);
                }
            } else if (event instanceof AgentStreamEvent.Complete complete) {
                record.put("prompt_tokens", complete.totalPromptTokens())
                        .put("completion_tokens", complete.totalCompletionTokens());
            }
        }
        if (record.has("completion_tokens")) return;
        if (budget != null && budget.stopped() != null) throw budget.stopped();
        if (lastError == null) throw new IllegalStateException("Missing completion event");
        if (lastError.code() == AgentErrorCode.LLM_CALL_FAILED && budget.frameworkModelRetriesExhausted()) {
            throw budget.stop(BirdRunBudget.Reason.MODEL_RETRIES_EXHAUSTED, record.required("run_id").asText());
        }
        throw new IllegalStateException("Agent error: " + lastError.code());
    }

    static Flux<AgentStreamEvent> budgetedAgentStream(ReactAgent agent, String runId, BirdRunBudget budget) {
        var params = RunnableParams.builder().conversationId(runId).build();
        return Flux.defer(() -> {
            var activity = budget.start("agent_stream", runId, Map.of());
            budget.cancelOnStop(activity, () -> {
                boolean sent = agent.stopStream(runId);
                budget.record("agent_task_registry", runId, Map.of("status",
                        agent.getTaskManager().hasRunningTask(runId) ? "registered" : "absent"));
                return sent;
            });
            return Flux.defer(() -> agent.streamForResult(BirdPromptBuilder.SUBMIT_SQL_REQUEST, params))
                    .doOnNext(event -> budget.record("agent_event", runId,
                            Map.of("type", event.getClass().getSimpleName(), "payload", JSON.valueToTree(event))))
                    .takeUntilOther(budget.stopSignal().flatMap(stopped -> {
                        budget.record("runner_stop_signal", runId, Map.of("reason", stopped.reason().code()));
                        return Mono.error(stopped);
                    }))
                    .doFinally(signal -> budget.finish(activity, signal.name().toLowerCase(java.util.Locale.ROOT),
                            Map.of("boundary", "runner_subscription")));
        });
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
