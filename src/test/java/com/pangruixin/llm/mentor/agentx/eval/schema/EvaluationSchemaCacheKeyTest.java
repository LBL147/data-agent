package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvaluationSchemaCacheKeyTest {

    @Test
    void includesAllIsolationDimensions() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        String hash = "a".repeat(64);

        EvaluationSchemaCacheKey key =
                EvaluationSchemaCacheKey.of(context, hash, "metadata-only-v1");

        assertEquals(context.targetId(), key.targetId());
        assertEquals(context.dbId(), key.dbId());
        assertEquals(context.target().schema().dataRevision(), key.dataRevision());
        assertEquals(context.target().schema().engineVersion(), key.engineVersion());
        assertEquals(hash, key.schemaHash());

        assertNotEquals(
                key,
                EvaluationSchemaCacheKey.of(context, "b".repeat(64), "metadata-only-v1"));
        assertNotEquals(
                key,
                EvaluationSchemaCacheKey.of(context, hash, "metadata-and-samples-v1"));

        EvaluationExecutionContext otherTarget = EvaluationSchemaTestFixtures.mappedContext(
                "other_db", Map.of("sample", "sample"));
        assertNotEquals(
                key,
                EvaluationSchemaCacheKey.of(otherTarget, hash, "metadata-only-v1"));
    }

    @Test
    void normalizesHashCaseAndRejectsInvalidValues() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        EvaluationSchemaCacheKey key =
                EvaluationSchemaCacheKey.of(context, "A".repeat(64), "metadata-only-v1");

        assertEquals("a".repeat(64), key.schemaHash());
        assertThrows(IllegalArgumentException.class,
                () -> EvaluationSchemaCacheKey.of(context, "not-a-hash", "metadata-only-v1"));
        assertThrows(IllegalArgumentException.class,
                () -> EvaluationSchemaCacheKey.of(context, "a".repeat(64), "../bad"));
    }
}
