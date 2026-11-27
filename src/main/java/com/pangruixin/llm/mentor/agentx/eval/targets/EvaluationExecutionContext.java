package com.pangruixin.llm.mentor.agentx.eval.targets;

import java.util.Objects;

/**
 * Immutable execution context for one public benchmark target.
 *
 * <p>The context deliberately contains only the resolved target metadata. It
 * does not hold a mutable DataSource or a request-scoped password; callers must
 * pass the target's DataSource explicitly to query or introspection services.</p>
 */
public record EvaluationExecutionContext(EvaluationTarget target) {

    public EvaluationExecutionContext {
        Objects.requireNonNull(target, "target 不能为空");
    }

    public static EvaluationExecutionContext of(EvaluationTarget target) {
        return new EvaluationExecutionContext(target);
    }

    public String targetId() {
        return target.targetId();
    }

    public String dbId() {
        return target.dbId();
    }

    public String schemaKey() {
        return target.schema().cacheKey();
    }
}
