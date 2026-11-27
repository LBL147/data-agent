package com.pangruixin.llm.mentor.agentx.eval.targets;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvaluationExecutionContextTest {

    @Test
    void resolvesKnownTargetAndDerivesIdentity() {
        EvaluationTarget target = formula1Target();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(target));
        EvaluationTargetResolver resolver = new EvaluationTargetResolver(registry);

        EvaluationExecutionContext context =
                resolver.resolveFromTrustedTargetId(EvaluationTargetRegistry.FORMULA_1_TARGET_ID);

        assertSame(target, context.target());
        assertEquals(EvaluationTargetRegistry.FORMULA_1_TARGET_ID, context.targetId());
        assertEquals(EvaluationTargetRegistry.FORMULA_1_DB_ID, context.dbId());
        assertEquals(target.schema().cacheKey(), context.schemaKey());
    }

    @Test
    void rejectsUnknownBlankAndMissingTargets() {
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.of(List.of(formula1Target()));
        EvaluationTargetResolver resolver = new EvaluationTargetResolver(registry);

        assertThrows(IllegalArgumentException.class,
                () -> resolver.resolveFromTrustedTargetId("bird-mini-dev/student_club"));
        assertThrows(IllegalArgumentException.class,
                () -> resolver.resolveFromTrustedTargetId(" "));
        assertThrows(NullPointerException.class,
                () -> EvaluationExecutionContext.of(null));
        assertThrows(NullPointerException.class,
                () -> new EvaluationTargetResolver(null));
    }

    @Test
    void schemaMappingRemainsImmutable() {
        EvaluationExecutionContext context = EvaluationExecutionContext.of(formula1Target());

        assertThrows(UnsupportedOperationException.class,
                () -> context.target().schema().tableMappings().put("new_table", "new_table"));
    }

    private static EvaluationTarget formula1Target() {
        return new EvaluationTarget(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                EvaluationTargetRegistry.FORMULA_1_CONNECTION_PROFILE_ID,
                "jdbc:mysql://127.0.0.1:13307/formula_1",
                "bird_ro",
                "unused-password",
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                "127.0.0.1",
                13307,
                EvaluationTargetRegistry.formula1Schema());
    }
}
