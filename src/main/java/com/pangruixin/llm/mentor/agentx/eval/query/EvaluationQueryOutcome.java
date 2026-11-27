package com.pangruixin.llm.mentor.agentx.eval.query;

import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;

import java.util.Objects;

/**
 * Immutable evidence for one evaluation query attempt.
 *
 * <p>{@code result} is null when Guard or EXPLAIN stopped the SQL before JDBC
 * execution. A non-null result means JDBC was invoked; the SQL itself may still
 * have failed.</p>
 */
public record EvaluationQueryOutcome(
        String targetId,
        String dbId,
        String schemaKey,
        String originalSql,
        String guardedSql,
        boolean guardPassed,
        String guardReason,
        boolean explainAllowed,
        String explainReason,
        SqlResult result) {

    public EvaluationQueryOutcome {
        targetId = requireText(targetId, "targetId");
        dbId = requireText(dbId, "dbId");
        schemaKey = requireText(schemaKey, "schemaKey");
        originalSql = Objects.requireNonNull(originalSql, "originalSql 不能为空");
        guardReason = guardReason == null ? "" : guardReason;
        explainReason = explainReason == null ? "" : explainReason;
    }

    public static EvaluationQueryOutcome guardRejected(
            EvaluationExecutionContext context, String originalSql, String reason) {
        return new EvaluationQueryOutcome(
                context.targetId(), context.dbId(), context.schemaKey(),
                originalSql, null, false, reason, false, "Guard 未通过，未执行 EXPLAIN", null);
    }

    public static EvaluationQueryOutcome explainRejected(
            EvaluationExecutionContext context, String originalSql,
            String guardedSql, String reason) {
        return new EvaluationQueryOutcome(
                context.targetId(), context.dbId(), context.schemaKey(),
                originalSql, guardedSql, true, "OK", false, reason, null);
    }

    public static EvaluationQueryOutcome executed(
            EvaluationExecutionContext context, String originalSql,
            String guardedSql, String explainReason, SqlResult result) {
        return new EvaluationQueryOutcome(
                context.targetId(), context.dbId(), context.schemaKey(),
                originalSql, guardedSql, true, "OK", true, explainReason,
                Objects.requireNonNull(result, "result 不能为空"));
    }

    public boolean executed() {
        return result != null;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return trimmed;
    }
}
