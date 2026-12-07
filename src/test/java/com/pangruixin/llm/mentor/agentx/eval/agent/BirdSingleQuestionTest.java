package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.agentx.ai.core.agent.ReactAgent;
import com.agentx.ai.core.exception.AgentErrorCode;
import com.agentx.ai.core.model.AgentStreamEvent;
import com.agentx.ai.core.model.RunnableParams;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.ArgumentCaptor;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.test.util.ReflectionTestUtils;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BirdSingleQuestionTest {
    @Test
    void s9ConsumesACompleteAnswerAfterAnIntermediateAgentError() {
        var agent = mock(ReactAgent.class);
        var message = new AgentStreamEvent.Error(AgentErrorCode.LLM_CALL_FAILED, "retry scheduled", "HTTP 503");
        when(agent.streamForResult(anyString(), any(RunnableParams.class))).thenReturn(Flux.just(
                new AgentStreamEvent.Text("{\"final_sql\":"), message,
                new AgentStreamEvent.Text("{\"final_sql\":\"SELECT 1\"}"), new AgentStreamEvent.Complete(5, 2)));
        var record = BirdSingleQuestionIT.JSON.createObjectNode().put("run_id", "retry-stream");
        var budget = new BirdRunBudget("retry-stream");
        var reply = new StringBuilder();

        ReflectionTestUtils.invokeMethod(BirdSingleQuestionIT.class, "streamAgent", agent,
                Duration.ofSeconds(20), record, reply, budget);

        assertEquals("SELECT 1", BirdSingleQuestionIT.submittedSql(reply.toString()));
        assertEquals(2, record.path("completion_tokens").asInt(-1));
        assertNull(budget.stopped());
        assertTrue(budget.events().stream().anyMatch(e -> "agent_event".equals(e.get("event")) && "Error".equals(e.get("type"))));
    }

    @Test
    void s9RejectsAnAgentStreamEndingWithAnErrorAndNoCompletion() {
        var agent = mock(ReactAgent.class);
        when(agent.streamForResult(anyString(), any(RunnableParams.class))).thenReturn(Flux.just(
                new AgentStreamEvent.Error(AgentErrorCode.CONCURRENT_EXECUTION, "terminal", "fixture")));
        var record = BirdSingleQuestionIT.JSON.createObjectNode().put("run_id", "failed-stream");
        var budget = new BirdRunBudget("failed-stream");
        var error = assertThrows(IllegalStateException.class, () -> ReflectionTestUtils.invokeMethod(
                BirdSingleQuestionIT.class, "streamAgent", agent, Duration.ofSeconds(20), record, new StringBuilder(), budget));

        assertTrue(error.getMessage().contains("CONCURRENT_EXECUTION"));
        assertFalse(record.has("completion_tokens"));
    }

    @Test
    void s9RecognizesFrameworkRetryExhaustionAfterTheStreamEnds() {
        var agent = mock(ReactAgent.class);
        var record = BirdSingleQuestionIT.JSON.createObjectNode().put("run_id", "retry-exhausted");
        var budget = new BirdRunBudget("retry-exhausted");
        when(agent.streamForResult(anyString(), any(RunnableParams.class))).thenReturn(Flux.defer(() -> {
            budget.frameworkModelError("reasoning", 3, false);
            return Flux.just(new AgentStreamEvent.Error(AgentErrorCode.LLM_CALL_FAILED, "retry exhausted", "fixture"));
        }));

        var error = assertThrows(BirdRunBudget.Stopped.class, () -> ReflectionTestUtils.invokeMethod(
                BirdSingleQuestionIT.class, "streamAgent", agent, Duration.ofSeconds(20), record, new StringBuilder(), budget));
        assertEquals(BirdRunBudget.Reason.MODEL_RETRIES_EXHAUSTED, error.reason());
        assertSame(error, budget.stopped());
    }

    @Test
    void onlyAcceptOneExplicitSubmission() {
        assertEquals("SELECT 7", BirdSingleQuestionIT.submittedSql("{\"final_sql\":\"SELECT 7\"}"));
        for (String bad : new String[]{"", "SELECT 7", "{\"sql\":\"SELECT 7\"}", "{\"final_sql\":\" \"}",
                "{\"final_sql\":\"a\",\"final_sql\":\"b\"}", "{\"final_sql\":\"a\"} {}"}) {
            assertNull(BirdSingleQuestionIT.submittedSql(bad));
        }
    }

    @Test
    void s9KeepsPreparationFailureAndLinksRecoveryInANewDirectory(@TempDir Path directory) throws Exception {
        var firstDir = directory.resolve("first");
        var first = BirdSingleQuestionIT.runS9Question(310, firstDir, () -> {
            throw new IllegalStateException("fixture preflight failure");
        }, null);
        assertEquals("run_failed", first.path("stop_reason").asText());
        assertEquals(20, first.path("budget").path("question_seconds").asInt());
        assertEquals(0, first.path("counts").path("model_calls").asInt(-1));
        var file = firstDir.resolve("result.json");
        String initial = Files.readString(file);
        var trace = Files.readAllLines(firstDir.resolve("trace.jsonl"));
        assertEquals("run_start", BirdSingleQuestionIT.JSON.readTree(trace.getFirst()).path("event").asText());
        assertTrue(trace.stream().anyMatch(line -> line.contains("\"event\":\"stop\"")));
        assertTrue(trace.stream().anyMatch(line -> line.contains("\"file\":\"result.json\"")));
        var retry = BirdSingleQuestionIT.runS9Question(310, directory.resolve("retry"), () -> {
            throw new IllegalStateException("fixture preflight failure");
        }, file);
        assertEquals(first.path("run_id").asText(), retry.path("resumed_from_run_id").asText());
        assertNotEquals(first.path("run_id").asText(), retry.path("run_id").asText());
        assertEquals(initial, Files.readString(file));
    }

    @Test
    void renderFirstQuestionFromS2Export() throws Exception {
        var question = BirdSingleQuestionIT.readQuestion(310);
        var context = EvaluationExecutionContext.of(EvaluationTestFixtures.studentClubTarget());
        var snapshot = BirdSingleQuestionIT.loadSnapshot(context);
        var prompt = new BirdPromptBuilder(snapshot)
                .build(question.required("question").asText(), question.required("evidence").asText()).text();
        assertEquals("student_club", question.required("db_id").asText());
        assertTrue(prompt.contains(question.required("question").asText()));
        assertTrue(prompt.contains(question.required("evidence").asText()));
        assertTrue(prompt.contains("link_to_event"));
        assertTrue(BirdPromptBuilder.SUBMIT_SQL_REQUEST.contains("\"final_sql\""));
    }

    @Test
    void baselineStreamsOnePromptWithSharedInstructionsAndReturnsExplicitSql() {
        String system = "Shared Schema, question and evidence";
        String user = BirdPromptBuilder.BASELINE_SUBMIT_SQL_REQUEST;
        assertEquals(user, BirdPromptBuilder.SUBMIT_SQL_REQUEST.replace(" You may use the tools to explore.", ""));
        assertTrue(user.contains("\nIn your final response"));
        var input = BirdSingleQuestionIT.JSON.createObjectNode().put("system", system).put("user", user);
        var chat = mock(ChatModel.class);
        when(chat.stream(any(Prompt.class))).thenReturn(Flux.just(
                new ChatResponse(List.of(new Generation(new AssistantMessage("{\"final_sql\":")))),
                new ChatResponse(List.of(new Generation(new AssistantMessage("\"SELECT 7\"}"))))));
        var reply = new StringBuilder();

        BirdSingleQuestionIT.streamBaseline(chat, input, Duration.ofSeconds(2), reply);

        var sent = ArgumentCaptor.forClass(Prompt.class);
        verify(chat).stream(sent.capture());
        verifyNoMoreInteractions(chat);
        assertEquals(List.of(new SystemMessage(system), new UserMessage(user)), sent.getValue().getInstructions());
        assertNull(sent.getValue().getOptions());
        assertEquals("SELECT 7", BirdSingleQuestionIT.submittedSql(reply.toString()));
    }

    @Test
    void batchRecoversSavedAnswerAndRetainsInterruptedAttempt(@TempDir Path directory) throws Exception {
        var question = BirdSingleQuestionIT.readQuestion(310);
        var item = new BirdBatchIT.BatchCase("agent", question, directory);
        var interrupted = Files.createDirectory(directory.resolve("interrupted-attempt"));
        var saved = Files.createDirectory(directory.resolve("submitted-attempt"));
        var mapper = BirdSingleQuestionIT.JSON;
        Files.writeString(saved.resolve("result.json"), "{}");

        assertEquals(saved, BirdBatchIT.findSavedAnswer(item));
        var interruption = mapper.readTree(interrupted.resolve("interrupted.json").toFile());
        assertEquals("interrupted", interruption.required("status").asText());
        assertTrue(interruption.required("correct").isNull());
        var firstRecord = Files.readString(interrupted.resolve("interrupted.json"));

        assertEquals(saved, BirdBatchIT.findSavedAnswer(item));
        assertEquals(firstRecord, Files.readString(interrupted.resolve("interrupted.json")));
    }

    @Test
    void batchKeepsDistinctWrongTimeoutAndUnscoredResults() {
        var mapper = BirdSingleQuestionIT.JSON;
        var answer = mapper.createObjectNode().put("run_id", "example").put("question_id", 310)
                .put("db_id", "student_club").put("mode", "agent").put("final_sql", "SELECT 7")
                .put("duration_ms", 10).put("answer_duration_ms", 5).put("status", "submitted")
                .put("phase", "model_stream").putNull("error");
        var verification = mapper.createObjectNode().put("correct", false).put("duration_ms", 2).putNull("error");
        var prediction = verification.putObject("prediction").put("status", "success");
        var gold = verification.putObject("gold").put("status", "success");
        var wrong = BirdBatchIT.terminalRow(answer, verification);
        assertEquals("completed", wrong.required("status").asText());
        assertEquals(mapper.getNodeFactory().booleanNode(false), wrong.required("correct"));

        prediction.put("status", "timeout").put("error", "query timeout");
        verification.putNull("correct").put("error", "prediction timed out");
        var timeout = BirdBatchIT.terminalRow(answer, verification);
        assertEquals("timeout", timeout.required("status").asText());
        assertTrue(timeout.required("correct").isNull());
        assertEquals("query timeout", timeout.required("prediction_error").asText());

        prediction.put("status", "success").putNull("error");
        gold.put("status", "error").put("error", "reference query failed");
        var unscored = BirdBatchIT.terminalRow(answer, verification);
        assertEquals("unscored", unscored.required("status").asText());
        assertTrue(unscored.required("correct").isNull());
        assertEquals("reference query failed", unscored.required("gold_error").asText());
    }
}
