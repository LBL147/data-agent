package com.pangruixin.llm.mentor.agentx.eval.agent;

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
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BirdSingleQuestionTest {
    @Test
    void onlyAcceptOneExplicitSubmission() {
        assertEquals("SELECT 7", BirdSingleQuestionIT.submittedSql("{\"final_sql\":\"SELECT 7\"}"));
        for (String bad : new String[]{"", "SELECT 7", "{\"sql\":\"SELECT 7\"}", "{\"final_sql\":\" \"}",
                "{\"final_sql\":\"a\",\"final_sql\":\"b\"}", "{\"final_sql\":\"a\"} {}"}) {
            assertNull(BirdSingleQuestionIT.submittedSql(bad));
        }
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
