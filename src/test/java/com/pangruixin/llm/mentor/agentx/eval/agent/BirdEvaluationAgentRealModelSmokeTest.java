package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.chatmodels.DeepSeekV4ChatModel;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.agentx.ai.core.model.RunnableParams;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.http.client.ReactorClientHttpRequestFactory;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.retry.policy.SimpleRetryPolicy;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestClient;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class BirdEvaluationAgentRealModelSmokeTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");
    private static final String QUESTION =
            "List the circuit identifiers in the current BIRD target.";
    private static final String RUN_INPUT =
            "Complete the current question in the system instructions and return the final SQL.";
    private static final int MAX_ROUNDS = 4;
    static final double TEMPERATURE = 0.0;
    static final int COMPLETION_MAX_TOKENS = 1024;
    static final Duration HTTP_TIMEOUT = Duration.ofSeconds(90);
    private static final Duration STREAM_TIMEOUT = Duration.ofSeconds(120);

    @Test
    void realModelReceivesBirdPromptAndFourToolsWithoutDatabaseAccess() {
        String apiKey = System.getenv("BIRD_EVAL_LLM_API_KEY");
        assumeTrue(apiKey != null && !apiKey.isBlank(),
                "未配置 BIRD_EVAL_LLM_API_KEY，跳过真实模型冒烟");

        String baseUrl = requiredEnv(
                "BIRD_EVAL_LLM_BASE_URL", "https://api.deepseek.com");
        String model = requiredEnv("BIRD_EVAL_LLM_MODEL", "deepseek-chat");
        URI endpoint = URI.create(baseUrl);
        assertNotNull(endpoint.getHost(), "模型 base URL 必须包含 host");

        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        EvaluationTarget target = EvaluationTestFixtures.formula1Target();
        EvaluationSchemaSnapshot snapshot = syntheticSnapshot(config, target);
        AtomicInteger databaseOpenAttempts = new AtomicInteger();
        EvaluationDataSourceManager dataSources = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(target),
                ignored -> {
                    databaseOpenAttempts.incrementAndGet();
                    throw new IllegalStateException("DB_DISABLED");
                });
        ExplainPrecheckService explainPrecheck =
                mock(ExplainPrecheckService.class);
        ReadOnlyQueryRunner queryRunner = mock(ReadOnlyQueryRunner.class);
        ChatModel chatModel = deepSeekChatModel(apiKey, baseUrl, model);

        ReactAgent agent = BirdEvaluationAgentFactory.create(
                config,
                snapshot,
                chatModel,
                dataSources,
                explainPrecheck,
                queryRunner,
                QUESTION,
                null,
                MAX_ROUNDS);

        assertEquals(4, agent.getTools().size());
        assertEquals(BirdEvaluationToolset.TOOL_NAMES, Set.copyOf(toolNames(agent)));
        assertFalse(agent.getInstructions().isBlank());
        assertEquals(snapshot.schemaHash(), extractSchemaHash(agent.getInstructions()));

        Instant startedAt = Instant.now();
        List<AgentStreamEvent> events;
        try {
            events = agent.streamForResult(RUN_INPUT, RunnableParams.empty())
                    .collectList()
                    .block(STREAM_TIMEOUT);
        } catch (RuntimeException e) {
            throw new AssertionError(
                    "真实模型调用失败：" + e.getClass().getSimpleName()
                            + "；凭据和请求头未记录", e);
        } finally {
            dataSources.close();
        }

        assertNotNull(events, "真实模型流在超时前没有完成");
        List<AgentStreamEvent.Complete> completes = events.stream()
                .filter(AgentStreamEvent.Complete.class::isInstance)
                .map(AgentStreamEvent.Complete.class::cast)
                .toList();
        List<AgentStreamEvent.Error> errors = events.stream()
                .filter(AgentStreamEvent.Error.class::isInstance)
                .map(AgentStreamEvent.Error.class::cast)
                .toList();
        List<AgentStreamEvent.ToolStart> toolStarts = events.stream()
                .filter(AgentStreamEvent.ToolStart.class::isInstance)
                .map(AgentStreamEvent.ToolStart.class::cast)
                .toList();
        String answer = events.stream()
                .filter(AgentStreamEvent.Text.class::isInstance)
                .map(AgentStreamEvent.Text.class::cast)
                .map(AgentStreamEvent.Text::content)
                .reduce("", String::concat);

        assertTrue(errors.isEmpty(),
                () -> "真实模型返回错误事件：" + errorSummary(errors));
        assertEquals(1, completes.size(), "真实模型冒烟必须恰好有一个完成事件");
        assertFalse(answer.isBlank(), "真实模型没有返回最终回答");
        verifyNoInteractions(explainPrecheck, queryRunner);

        AgentStreamEvent.Complete complete = completes.getFirst();
        long elapsedMs = Duration.between(startedAt, Instant.now()).toMillis();
        long promptTokens = complete.totalPromptTokens();
        long completionTokens = complete.totalCompletionTokens();

        System.out.println("BIRD_SMOKE_STATUS=SUCCESS");
        System.out.println("BIRD_SMOKE_PROVIDER=deepseek");
        System.out.println("BIRD_SMOKE_MODEL=" + model);
        System.out.println("BIRD_SMOKE_BASE_HOST=" + endpoint.getHost());
        System.out.println("BIRD_SMOKE_MAX_ROUNDS=" + MAX_ROUNDS);
        System.out.println("BIRD_SMOKE_QUESTION=" + QUESTION);
        System.out.println("BIRD_SMOKE_SCHEMA_HASH=" + snapshot.schemaHash());
        System.out.println("BIRD_SMOKE_PROMPT_SHA256="
                + sha256(agent.getInstructions()));
        System.out.println("BIRD_SMOKE_PROMPT_CODE_POINTS="
                + agent.getInstructions().codePointCount(
                        0, agent.getInstructions().length()));
        System.out.println("BIRD_SMOKE_AGENT_TOOL_NAMES="
                + String.join(",", toolNames(agent)));
        System.out.println("BIRD_SMOKE_TOOL_CALL_COUNT=" + toolStarts.size());
        for (int i = 0; i < toolStarts.size(); i++) {
            AgentStreamEvent.ToolStart tool = toolStarts.get(i);
            System.out.println("BIRD_SMOKE_TOOL_CALL_" + (i + 1) + "="
                    + tool.toolName() + "|" + oneLine(tool.arguments(), 320));
        }
        System.out.println("BIRD_SMOKE_ELAPSED_MS=" + elapsedMs);
        System.out.println("BIRD_SMOKE_PROMPT_TOKENS=" + promptTokens);
        System.out.println("BIRD_SMOKE_COMPLETION_TOKENS=" + completionTokens);
        System.out.println("BIRD_SMOKE_ANSWER_CHARS=" + answer.length());
        System.out.println("BIRD_SMOKE_ANSWER_SHA256=" + sha256(answer));
        System.out.println("BIRD_SMOKE_DB_OPEN_ATTEMPTS="
                + databaseOpenAttempts.get());
        System.out.println("BIRD_SMOKE_DB_CONNECTIONS_CREATED=0");
        System.out.println("BIRD_SMOKE_EXPLAIN_CALLS=0");
        System.out.println("BIRD_SMOKE_RUNNER_CALLS=0");
        System.out.println("BIRD_SMOKE_ANSWER_BEGIN");
        System.out.println(answer);
        System.out.println("BIRD_SMOKE_ANSWER_END");
    }

    static ChatModel deepSeekChatModel(
            String apiKey,
            String baseUrl,
            String model) {
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(HTTP_TIMEOUT);
        return deepSeekChatModel(apiKey, baseUrl, model, httpClient);
    }

    static ChatModel deepSeekChatModel(String apiKey, String baseUrl, String model, BirdRunBudget budget) {
        return BirdBudgetedChatModel.create(budget, HttpClient.create().responseTimeout(HTTP_TIMEOUT),
                client -> deepSeekChatModel(apiKey, baseUrl, model, client));
    }

    private static ChatModel deepSeekChatModel(String apiKey, String baseUrl, String model, HttpClient httpClient) {
        DeepSeekApi api = DeepSeekApi.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .restClientBuilder(RestClient.builder()
                        .requestFactory(
                                new ReactorClientHttpRequestFactory(httpClient)))
                .webClientBuilder(WebClient.builder()
                        .clientConnector(
                                new ReactorClientHttpConnector(httpClient)))
                .build();
        DeepSeekChatOptions options = DeepSeekChatOptions.builder()
                .model(model)
                .temperature(TEMPERATURE)
                .maxTokens(COMPLETION_MAX_TOKENS)
                .build();
        RetryTemplate retryTemplate = new RetryTemplate();
        retryTemplate.setRetryPolicy(new SimpleRetryPolicy(1));
        return DeepSeekV4ChatModel.builder()
                .deepSeekApi(api)
                .defaultOptions(options)
                .retryTemplate(retryTemplate)
                .build();
    }

    private static EvaluationSchemaSnapshot syntheticSnapshot(
            BenchmarkBirdConfig config,
            EvaluationTarget target) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        target.schema().canonicalTableNames().stream().sorted().forEach(table -> {
            String column = switch (table) {
                case "circuits" -> "circuitId";
                case "drivers" -> "driverId";
                default -> "id";
            };
            tables.put(table, new Mschema.TableDef(
                    "synthetic " + table,
                    Map.of(column, new Mschema.FieldDef(
                            "INT", true, false, "synthetic " + column,
                            List.of()))));
        });
        Mschema schema = new Mschema(target.dbId(), tables, List.of());
        return EvaluationSchemaSnapshot.of(
                EvaluationExecutionContext.of(target),
                schema,
                config.requireTarget(target.dbId()).schemaPolicy());
    }

    private static List<String> toolNames(ReactAgent agent) {
        List<String> names = new ArrayList<>();
        agent.getTools().forEach(tool ->
                names.add(tool.getToolDefinition().name()));
        return List.copyOf(names);
    }

    private static String extractSchemaHash(String instructions) {
        for (String line : instructions.split("\\R")) {
            if (line.startsWith("schema_hash: ")) {
                return line.substring("schema_hash: ".length()).trim();
            }
        }
        throw new AssertionError("BIRD 提示词缺少 schema_hash");
    }

    private static String requiredEnv(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private static String errorSummary(List<AgentStreamEvent.Error> errors) {
        return errors.stream()
                .map(error -> error.code() + ": " + error.message())
                .toList()
                .toString();
    }

    private static String oneLine(String value, int maxChars) {
        if (value == null) {
            return "<null>";
        }
        String normalized = value.replace('\r', ' ').replace('\n', ' ');
        return normalized.length() <= maxChars
                ? normalized
                : normalized.substring(0, maxChars) + "...";
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().withUpperCase().formatHex(
                    digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("计算 SHA-256 失败", e);
        }
    }
}
