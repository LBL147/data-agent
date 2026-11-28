package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryOutcome;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdEvaluationSqlRendererTest {

    @Test
    void previewsAtMostTwentyRowsAndLabelsProbeAsNotFinal() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int i = 1; i <= 25; i++) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("position", i);
            rows.add(row);
        }
        SqlResult result = SqlResult.ok(
                "SELECT position FROM results LIMIT 200",
                List.of("position"),
                List.of(),
                rows,
                25,
                false,
                6);
        EvaluationQueryOutcome outcome = EvaluationQueryOutcome.executed(
                context(), "SELECT position FROM results",
                result.executedSql(), "OK", result);

        String rendered = BirdEvaluationSqlRenderer.render(outcome);

        assertTrue(rendered.contains("| 20 |"));
        assertFalse(rendered.contains("| 21 |"));
        assertTrue(rendered.contains("结果预览（最多 20 行）"));
        assertTrue(rendered.contains("不是最终 SQL 提交"));
    }

    @Test
    void rendersEmptyAndFailedProbeResultsExplicitly() {
        EvaluationQueryOutcome empty = EvaluationQueryOutcome.executed(
                context(), "SELECT * FROM circuits",
                "SELECT * FROM circuits LIMIT 200", "OK",
                SqlResult.ok(
                        "SELECT * FROM circuits LIMIT 200",
                        List.of("circuitId"), List.of(), List.of(), 0, false, 2));
        EvaluationQueryOutcome failed = EvaluationQueryOutcome.executed(
                context(), "SELECT missing FROM circuits",
                "SELECT missing FROM circuits LIMIT 200", "OK",
                SqlResult.fail(
                        "SELECT missing FROM circuits LIMIT 200",
                        "字段不存在", 3));

        String emptyRendered = BirdEvaluationSqlRenderer.render(empty);
        String failedRendered = BirdEvaluationSqlRenderer.render(failed);

        assertTrue(emptyRendered.contains("空结果集"));
        assertTrue(failedRendered.contains("执行失败"));
        assertTrue(failedRendered.contains("字段不存在"));
    }

    private static EvaluationExecutionContext context() {
        return EvaluationExecutionContext.of(
                EvaluationTestFixtures.formula1Target());
    }
}
