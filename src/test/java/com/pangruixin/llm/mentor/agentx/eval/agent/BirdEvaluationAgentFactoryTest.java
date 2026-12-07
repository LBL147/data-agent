package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.interrupt.InMemoryPauseStateStore;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPrompt;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.netty.http.client.HttpClient;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class BirdEvaluationAgentFactoryTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");
    private static final String QUESTION =
            "List the circuit identifiers in the current BIRD target.";
    private static final String EVIDENCE =
            "Official evidence: circuits stores circuit identifiers.";
    private static final int MAX_ROUNDS = 12;

    @Test
    void budgetedAgentKeepsTheActualAgentXToolIdAndRoundCount() {
        var fixture = fixture();
        var budget = new BirdRunBudget("tool-context");
        var message = AssistantMessage.builder().content("").toolCalls(List.of(
                new AssistantMessage.ToolCall("fixture-call", "function", "executeSql", "{\"sql\":\"\"}"))).build();
        when(fixture.chatModel.stream(any(Prompt.class))).thenReturn(
                Flux.just(new ChatResponse(List.of(new Generation(message)))))
                .thenReturn(Flux.just(new ChatResponse(List.of(new Generation(new AssistantMessage("fixture answer"))))));
        var chat = BirdBudgetedChatModel.create(budget, HttpClient.create(), client -> fixture.chatModel);
        var agent = BirdEvaluationAgentFactory.create(fixture.config, fixture.snapshot, chat, fixture.manager,
                fixture.explainPrecheck, fixture.queryRunner, QUESTION, EVIDENCE, budget.limits().maxRounds(), budget);

        var events = BirdSingleQuestionIT.budgetedAgentStream(agent, "tool-context", budget).collectList()
                .block(Duration.ofSeconds(5));
        assertTrue(events.stream().anyMatch(AgentStreamEvent.Complete.class::isInstance));
        var actual = budget.events().stream().filter(row -> "tool_start".equals(row.get("event"))).findFirst().orElseThrow();
        assertEquals("fixture-call", actual.get("call_id"));
        assertEquals("executeSql", actual.get("name"));
        assertTrue(budget.events().stream().anyMatch(row -> "sql_result".equals(row.get("event"))
                && "fixture-call".equals(row.get("call_id")) && "failure".equals(row.get("outcome"))));
        assertEquals(2, budget.counts().get("model_call"));
        assertEquals(List.of(1L, 2L), budget.events().stream().filter(row -> "framework_round".equals(row.get("event")))
                .map(row -> row.get("round")).toList());
        assertEquals(0, fixture.opens.get());
    }

    @Test
    void stopClosesAdmissionBeforeTheRegisteredAgentSubscriptionIsCancelled() throws Exception {
        var fixture = fixture();
        var budget = new BirdRunBudget("cancel-context");
        var subscribed = new CountDownLatch(1);
        var cancelled = new CountDownLatch(1);
        when(fixture.chatModel.stream(any(Prompt.class))).thenReturn(Flux.<ChatResponse>never()
                .doOnSubscribe(subscription -> subscribed.countDown()).doOnCancel(cancelled::countDown));
        var chat = BirdBudgetedChatModel.create(budget, HttpClient.create(), client -> fixture.chatModel);
        var agent = BirdEvaluationAgentFactory.create(fixture.config, fixture.snapshot, chat, fixture.manager,
                fixture.explainPrecheck, fixture.queryRunner, QUESTION, EVIDENCE, budget.limits().maxRounds(), budget);
        var stream = BirdSingleQuestionIT.budgetedAgentStream(agent, "cancel-context", budget).collectList().toFuture();
        try {
            assertTrue(subscribed.await(5, TimeUnit.SECONDS));
            assertTrue(agent.getTaskManager().hasRunningTask("cancel-context"));
            budget.stop(BirdRunBudget.Reason.QUESTION_TIMEOUT, "cancel-context");
            assertTrue(cancelled.await(5, TimeUnit.SECONDS));
            stream.handle((answer, error) -> null).get(5, TimeUnit.SECONDS);
            var events = budget.events();
            var terminal = events.stream().filter(row -> "stop".equals(row.get("event"))).findFirst().orElseThrow();
            var cancellation = events.stream().filter(row -> "cancel_requested".equals(row.get("event"))).findFirst().orElseThrow();
            assertTrue((long) terminal.get("sequence") < (long) cancellation.get("sequence"));
            assertThrows(BirdRunBudget.Stopped.class, () -> budget.startModel("round"));
            assertEquals(1, budget.counts().get("model_call"));
        } finally {
            stream.cancel(true);
        }
    }

    @Test
    void buildsExactlyFourBirdToolsWithoutTouchingModelOrDatabase() {
        Fixture fixture = fixture();

        ReactAgent agent = fixture.create();

        assertEquals(4, agent.getTools().size());
        assertEquals(BirdEvaluationToolset.TOOL_NAMES, toolNames(agent));
        assertEquals(BirdEvaluationAgentFactory.AGENT_NAME, agent.getName());
        assertEquals(BirdEvaluationAgentFactory.AGENT_DESCRIPTION, agent.getDescription());
        assertEquals(MAX_ROUNDS, agent.getMaxRounds());
        assertSame(fixture.chatModel, agent.getChatModel());
        assertFalse(BirdEvaluationAgentFactory.class.isAnnotationPresent(Component.class));
        assertEquals(0, fixture.opens.get());
        verify(fixture.chatModel, never()).call(any(Prompt.class));
        verify(fixture.chatModel, never()).stream(any(Prompt.class));
        verifyNoInteractions(fixture.explainPrecheck, fixture.queryRunner);
    }

    @Test
    void usesOnlyTheBirdPromptAndQuestionInput() {
        Fixture fixture = fixture();
        ReactAgent agent = fixture.create();
        BirdPrompt expected =
                new BirdPromptBuilder(fixture.snapshot).build(QUESTION, EVIDENCE);

        String instructions = agent.getInstructions();

        assertEquals(expected.text(), instructions);
        assertTrue(instructions.contains("target_id: bird-mini-dev/formula_1"));
        assertTrue(instructions.contains("db_id: formula_1"));
        assertTrue(instructions.contains("【Schema】"));
        assertTrue(instructions.contains("【Question】"));
        assertTrue(instructions.contains(QUESTION));
        assertTrue(instructions.contains("【Official evidence】"));
        assertTrue(instructions.contains(EVIDENCE));
        for (String forbidden : List.of(
                "Sakila", "sakila", "豆豆", "currentTime", "LookupGlossary",
                "SkillsTool", "tool_search", "agentx_session", "sys_user",
                "user_profile")) {
            assertFalse(instructions.contains(forbidden), forbidden);
        }
    }

    @Test
    void buildsStudentClubAgentFromItsOwnTarget() {
        Fixture fixture = fixture(EvaluationTestFixtures.studentClubTarget());

        ReactAgent agent = fixture.create("List all members.", null, MAX_ROUNDS);
        String instructions = agent.getInstructions();

        assertTrue(instructions.contains("target_id: bird-mini-dev/student_club"));
        assertTrue(instructions.contains("db_id: student_club"));
        assertTrue(instructions.contains("member"));
        assertFalse(instructions.contains("circuits"));
        assertEquals(4, agent.getTools().size());
        assertEquals(0, fixture.opens.get());
        verify(fixture.chatModel, never()).call(any(Prompt.class));
        verify(fixture.chatModel, never()).stream(any(Prompt.class));
        verifyNoInteractions(fixture.explainPrecheck, fixture.queryRunner);
    }

    @Test
    void doesNotAttachSessionTraceDataSourceOrDeferredTools() {
        ReactAgent agent = fixture().create();

        assertFalse((Boolean) readField(agent, "enableSession"));
        assertFalse((Boolean) readField(agent, "enableTrace"));
        assertNull(readField(agent, "dataSource"));
        assertNull(readField(agent, "sessionMessageStore"));
        assertNull(readField(agent, "conversationStore"));
        assertNull(readField(agent, "traceStore"));
        assertNull(readField(agent, "deferredToolRegistry"));
        assertTrue(readField(agent, "stateStore")
                instanceof InMemoryPauseStateStore);
        assertTrue(agent.getAdvisors().isEmpty());
    }

    @Test
    void rejectsMismatchedTargetBeforeAnyInteraction() {
        Fixture fixture = fixture();
        EvaluationTarget otherTarget =
                EvaluationTestFixtures.syntheticTarget("superhero");
        EvaluationSchemaSnapshot otherSnapshot =
                snapshot(fixture.config, otherTarget);

        assertThrows(IllegalArgumentException.class, () ->
                BirdEvaluationAgentFactory.create(
                        fixture.config,
                        otherSnapshot,
                        fixture.chatModel,
                        fixture.manager,
                        fixture.explainPrecheck,
                        fixture.queryRunner,
                        QUESTION,
                        EVIDENCE,
                        MAX_ROUNDS));

        assertEquals(0, fixture.opens.get());
        verifyNoInteractions(
                fixture.chatModel, fixture.explainPrecheck, fixture.queryRunner);
    }

    @Test
    void rejectsInvalidQuestionAndRoundBounds() {
        Fixture fixture = fixture();

        assertThrows(IllegalArgumentException.class, () ->
                fixture.create("   ", EVIDENCE, MAX_ROUNDS));
        assertThrows(IllegalArgumentException.class, () ->
                fixture.create(QUESTION, EVIDENCE, 0));
        assertThrows(IllegalArgumentException.class, () ->
                fixture.create(QUESTION, EVIDENCE,
                        BirdEvaluationAgentFactory.MAX_ROUNDS + 1));

        assertEquals(0, fixture.opens.get());
        verifyNoInteractions(
                fixture.chatModel, fixture.explainPrecheck, fixture.queryRunner);
    }

    @Test
    void rejectsDisallowedEvidenceAndPromptContractMismatch() {
        Fixture fixture = fixture();
        BenchmarkBirdConfig noEvidenceConfig = withPromptPolicy(
                fixture.config,
                BirdPromptBuilder.CONTRACT_VERSION,
                "forbidden");
        BenchmarkBirdConfig wrongContractConfig = withPromptPolicy(
                fixture.config,
                "bird-prompt-isolation-v1",
                "allowed");

        assertThrows(IllegalArgumentException.class, () ->
                BirdEvaluationAgentFactory.create(
                        noEvidenceConfig,
                        fixture.snapshot,
                        fixture.chatModel,
                        fixture.manager,
                        fixture.explainPrecheck,
                        fixture.queryRunner,
                        QUESTION,
                        EVIDENCE,
                        MAX_ROUNDS));
        assertThrows(IllegalArgumentException.class, () ->
                BirdEvaluationAgentFactory.create(
                        wrongContractConfig,
                        fixture.snapshot,
                        fixture.chatModel,
                        fixture.manager,
                        fixture.explainPrecheck,
                        fixture.queryRunner,
                        QUESTION,
                        EVIDENCE,
                        MAX_ROUNDS));

        assertEquals(0, fixture.opens.get());
        verifyNoInteractions(
                fixture.chatModel, fixture.explainPrecheck, fixture.queryRunner);
    }

    @Test
    void rejectsMissingChatModelBeforeAnyInteraction() {
        Fixture fixture = fixture();

        assertThrows(NullPointerException.class, () ->
                BirdEvaluationAgentFactory.create(
                        fixture.config,
                        fixture.snapshot,
                        null,
                        fixture.manager,
                        fixture.explainPrecheck,
                        fixture.queryRunner,
                        QUESTION,
                        EVIDENCE,
                        MAX_ROUNDS));

        assertEquals(0, fixture.opens.get());
        verifyNoInteractions(
                fixture.explainPrecheck, fixture.queryRunner);
    }

    private static Set<String> toolNames(ReactAgent agent) {
        return agent.getTools().stream()
                .map(ToolCallback::getToolDefinition)
                .map(definition -> definition.name())
                .collect(Collectors.toSet());
    }

    private static Object readField(ReactAgent agent, String name) {
        try {
            Field field = ReactAgent.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(agent);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("无法读取 ReactAgent." + name, e);
        }
    }

    private static BenchmarkBirdConfig withPromptPolicy(
            BenchmarkBirdConfig config,
            String promptContract,
            String officialEvidence) {
        return new BenchmarkBirdConfig(
                config.configVersion(),
                config.profile(),
                config.status(),
                config.targets().stream()
                        .map(target -> new BenchmarkBirdConfig.Target(
                                target.targetId(),
                                target.dbId(),
                                target.schemaPolicy(),
                                promptContract))
                        .toList(),
                new BenchmarkBirdConfig.Prompt(
                        config.prompt().identity(),
                        officialEvidence,
                        config.prompt().businessGlossary(),
                        config.prompt().currentTime(),
                        config.prompt().skills(),
                        config.prompt().sessionFiles(),
                        config.prompt().maxPromptCodePoints()),
                config.tools(),
                config.sqlPolicy(),
                config.evidence(),
                config.pendingVerification());
    }

    private static Fixture fixture() {
        return fixture(EvaluationTestFixtures.formula1Target());
    }

    private static Fixture fixture(EvaluationTarget target) {
        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        EvaluationSchemaSnapshot snapshot = snapshot(config, target);
        HikariDataSource dataSource = mock(HikariDataSource.class);
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(target),
                ignored -> {
                    opens.incrementAndGet();
                    return dataSource;
                });
        ExplainPrecheckService explainPrecheck =
                mock(ExplainPrecheckService.class);
        ReadOnlyQueryRunner queryRunner = mock(ReadOnlyQueryRunner.class);
        ChatModel chatModel = mock(ChatModel.class);
        return new Fixture(
                config, snapshot, manager, explainPrecheck, queryRunner,
                chatModel, opens);
    }

    private static EvaluationSchemaSnapshot snapshot(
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
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
    }

    private record Fixture(
            BenchmarkBirdConfig config,
            EvaluationSchemaSnapshot snapshot,
            EvaluationDataSourceManager manager,
            ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner,
            ChatModel chatModel,
            AtomicInteger opens) {

        private ReactAgent create() {
            return create(QUESTION, EVIDENCE, MAX_ROUNDS);
        }

        private ReactAgent create(
                String question,
                String evidence,
                int maxRounds) {
            return BirdEvaluationAgentFactory.create(
                    config,
                    snapshot,
                    chatModel,
                    manager,
                    explainPrecheck,
                    queryRunner,
                    question,
                    evidence,
                    maxRounds);
        }
    }
}
