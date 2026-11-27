package com.pangruixin.llm.mentor.agentx.eval.targets;

import java.util.Objects;

/**
 * Resolves a server-trusted target id into an immutable evaluation context.
 *
 * <p>This resolver performs no connection attempt. Unknown or blank ids fail
 * before any tool or database call can use them.</p>
 */
public final class EvaluationTargetResolver {

    private final EvaluationTargetRegistry registry;

    public EvaluationTargetResolver(EvaluationTargetRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry 不能为空");
    }

    public EvaluationExecutionContext resolveFromTrustedTargetId(String targetId) {
        return EvaluationExecutionContext.of(registry.requireByTargetId(targetId));
    }
}
