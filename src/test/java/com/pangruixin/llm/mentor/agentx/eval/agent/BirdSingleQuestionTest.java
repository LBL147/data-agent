package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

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
}
