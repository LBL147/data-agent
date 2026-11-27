package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EvaluationSchemaSnapshotTest {

    @Test
    void snapshotExposesTargetRevisionEngineHashAndPolicy() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        Mschema schema = EvaluationSchemaTestFixtures.formula1Metadata();

        EvaluationSchemaSnapshot snapshot = EvaluationSchemaSnapshot.of(
                context, schema, EvaluationSchemaSnapshot.METADATA_ONLY_V1);
        EvaluationSchemaCacheKey key = snapshot.cacheKey();

        assertEquals(context.targetId(), key.targetId());
        assertEquals(context.dbId(), key.dbId());
        assertEquals("minidev1024-20261026", key.dataRevision());
        assertEquals("mysql-8.4.0", key.engineVersion());
        assertEquals(EvaluationSchemaHasher.hash(schema), key.schemaHash());
        assertEquals(EvaluationSchemaSnapshot.METADATA_ONLY_V1, key.artifactPolicy());
    }

    @Test
    void changingPolicyOrSchemaChangesCacheIdentity() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        EvaluationSchemaSnapshot metadata = EvaluationSchemaSnapshot.of(
                context,
                EvaluationSchemaTestFixtures.formula1Metadata(),
                EvaluationSchemaSnapshot.METADATA_ONLY_V1);
        EvaluationSchemaSnapshot otherPolicy = EvaluationSchemaSnapshot.of(
                context,
                metadata.schema(),
                "metadata-and-samples-v1");

        Map<String, Mschema.TableDef> tables =
                new LinkedHashMap<>(metadata.schema().tables());
        tables.put("circuits", new Mschema.TableDef(
                "circuits",
                Map.of("circuitId",
                        EvaluationSchemaTestFixtures.field("INT", true, false, ""))));
        EvaluationSchemaSnapshot changedSchema = EvaluationSchemaSnapshot.of(
                context,
                new Mschema(context.dbId(), tables, List.of()),
                EvaluationSchemaSnapshot.METADATA_ONLY_V1);

        assertNotEquals(metadata.cacheKey(), otherPolicy.cacheKey());
        assertNotEquals(metadata.cacheKey(), changedSchema.cacheKey());
    }

    @Test
    void rejectsTamperedHashOrUnknownTableSet() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        Mschema schema = EvaluationSchemaTestFixtures.formula1Metadata();

        assertThrows(IllegalArgumentException.class,
                () -> new EvaluationSchemaSnapshot(
                        context,
                        schema,
                        "0".repeat(64),
                        EvaluationSchemaSnapshot.METADATA_ONLY_V1));

        Map<String, Mschema.TableDef> extraTables = new LinkedHashMap<>(schema.tables());
        extraTables.put("__unexpected", new Mschema.TableDef("", Map.of()));
        assertThrows(IllegalArgumentException.class,
                () -> EvaluationSchemaSnapshot.of(
                        context,
                        new Mschema(context.dbId(), extraTables, List.of()),
                        EvaluationSchemaSnapshot.METADATA_ONLY_V1));
    }

    @Test
    void rejectsForeignKeyToUnknownTable() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.formula1Context();
        Mschema schema = EvaluationSchemaTestFixtures.formula1Metadata();
        Mschema invalid = new Mschema(
                schema.dbId(),
                schema.tables(),
                List.of(new Mschema.FkDef(
                        "circuits", "circuitId", "__missing", "id")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> EvaluationSchemaSnapshot.of(
                        context, invalid, EvaluationSchemaSnapshot.METADATA_ONLY_V1));
        assertTrue(error.getMessage().contains("外键"));
    }
}
