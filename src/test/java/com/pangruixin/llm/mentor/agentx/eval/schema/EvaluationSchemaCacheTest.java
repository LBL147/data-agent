package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationSchemaCacheTest {

    @Test
    void storesOnlyExactCacheIdentity() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        EvaluationSchemaSnapshot first = snapshot(context, "");
        EvaluationSchemaSnapshot changed = snapshot(context, "changed comment");
        EvaluationSchemaCache cache = new EvaluationSchemaCache();

        cache.put(first);

        assertSame(first, cache.find(first.cacheKey()).orElseThrow());
        assertTrue(cache.find(changed.cacheKey()).isEmpty());
        assertEquals(1, cache.size());
    }

    @Test
    void differentPolicyDoesNotReuseSnapshot() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        EvaluationSchemaSnapshot metadata = EvaluationSchemaSnapshot.of(
                context,
                EvaluationSchemaTestFixtures.formula1Metadata(),
                EvaluationSchemaSnapshot.METADATA_ONLY_V1);
        EvaluationSchemaSnapshot sampled = EvaluationSchemaSnapshot.of(
                context, metadata.schema(), "metadata-and-samples-v1");
        EvaluationSchemaCache cache = new EvaluationSchemaCache();

        cache.put(metadata);
        cache.put(sampled);

        assertEquals(2, cache.size());
        assertTrue(cache.find(metadata.cacheKey()).isPresent());
        assertTrue(cache.find(sampled.cacheKey()).isPresent());
    }

    @Test
    void removeAndClearAffectOnlyEvaluationCache() {
        EvaluationSchemaCache cache = new EvaluationSchemaCache();
        EvaluationSchemaSnapshot snapshot = snapshot(
                EvaluationSchemaTestFixtures.formula1Context(), "");
        cache.put(snapshot);

        assertTrue(cache.remove(snapshot.cacheKey()).isPresent());
        assertEquals(0, cache.size());

        cache.put(snapshot);
        cache.clear();
        assertEquals(0, cache.size());
    }

    private static EvaluationSchemaSnapshot snapshot(
            EvaluationExecutionContext context,
            String circuitsComment) {
        Map<String, Mschema.TableDef> tables =
                new LinkedHashMap<>(EvaluationSchemaTestFixtures.formula1Metadata().tables());
        tables.put("circuits", new Mschema.TableDef(circuitsComment, Map.of()));
        return EvaluationSchemaSnapshot.of(
                context,
                new Mschema(context.dbId(), tables, List.of()),
                EvaluationSchemaSnapshot.METADATA_ONLY_V1);
    }
}
