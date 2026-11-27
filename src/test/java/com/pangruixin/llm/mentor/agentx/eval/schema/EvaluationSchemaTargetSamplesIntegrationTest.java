package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EvaluationSchemaTargetSamplesIntegrationTest {

    @Test
    void combinesOfficialDescriptionsWithOnlyControlledTargetSamples() {
        EvaluationExecutionContext context = EvaluationSchemaTestFixtures.mappedContext(
                "sample_db", Map.of("p_drivers", "drivers"));
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(context.target()),
                ignored -> dataSource);
        MschemaIntrospector introspector = mock(MschemaIntrospector.class);
        Mschema physical = physicalSchema();
        when(introspector.readSchema(
                same(dataSource),
                eq(context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(physical);

        BirdSchemaDescriptionCatalog descriptions =
                mock(BirdSchemaDescriptionCatalog.class);
        when(descriptions.select(context.dbId())).thenReturn(officialDescription());
        EvaluationSamplePolicy policy =
                new EvaluationSamplePolicy(3, 30, 10, 2);
        Mschema sampledPhysical = withSamples(
                physical, "p_drivers", "forename", "Lewis", "Max");
        EvaluationSchemaSampleCollector collector =
                mock(EvaluationSchemaSampleCollector.class);
        when(collector.collect(same(dataSource), same(physical), same(policy)))
                .thenReturn(sampledPhysical);

        EvaluationSchemaService service =
                new EvaluationSchemaService(manager, introspector);
        EvaluationSchemaSnapshot metadataOnly =
                service.snapshotMetadata(context);
        EvaluationSchemaSnapshot described =
                service.snapshotMetadataWithOfficialDescriptions(context, descriptions);
        EvaluationSchemaSnapshot combined =
                service.snapshotMetadataWithOfficialDescriptionsAndTargetSamples(
                        context, descriptions, policy, collector);

        assertEquals(
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1,
                combined.artifactPolicy());
        assertNotEquals(metadataOnly.schemaHash(), described.schemaHash());
        assertNotEquals(described.schemaHash(), combined.schemaHash());
        assertNotEquals(metadataOnly.schemaHash(), combined.schemaHash());
        assertNotEquals(metadataOnly.cacheKey(), described.cacheKey());
        assertNotEquals(described.cacheKey(), combined.cacheKey());

        Mschema.FieldDef metadataField = metadataOnly.schema()
                .tables().get("drivers").fields().get("forename");
        Mschema.FieldDef describedField = described.schema()
                .tables().get("drivers").fields().get("forename");
        Mschema.FieldDef combinedField = combined.schema()
                .tables().get("drivers").fields().get("forename");
        assertEquals(List.of(), metadataField.examples());
        assertEquals(List.of(), describedField.examples());
        assertEquals("first name", describedField.comment());
        assertEquals(List.of("Lewis", "Max"), combinedField.examples());
        assertEquals("first name", combinedField.comment());

        EvaluationSchemaCache cache = new EvaluationSchemaCache();
        cache.put(metadataOnly);
        cache.put(described);
        cache.put(combined);
        assertEquals(3, cache.size());
        assertSame(combined, cache.find(combined.cacheKey()).orElseThrow());

        BirdSchemaProvider provider = new BirdSchemaProvider(combined);
        String output = provider.describeTables(List.of("drivers"));
        assertTrue(output.contains("first name"));
        assertTrue(output.contains("Examples: [Lewis, Max]"));
        assertFalse(output.contains("Sepang"));
        assertFalse(output.contains("p_drivers"));
        verify(collector).collect(same(dataSource), same(physical), same(policy));
    }

    private static BirdSchemaDescription officialDescription() {
        Map<String, BirdSchemaDescription.Field> fields = new LinkedHashMap<>();
        fields.put("driver_id", new BirdSchemaDescription.Field(
                "int", "", "[]"));
        fields.put("forename", new BirdSchemaDescription.Field(
                "varchar", "first name", "[\"Sepang\"]"));
        BirdSchemaDescription.Table table = new BirdSchemaDescription.Table(
                "drivers",
                fields,
                Set.of("driver_id"),
                List.of());
        return new BirdSchemaDescription(
                "sample_db", Map.of("drivers", table));
    }

    private static Mschema physicalSchema() {
        Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
        fields.put("driver_id", EvaluationSchemaTestFixtures.field(
                "INT", true, false, ""));
        fields.put("forename", EvaluationSchemaTestFixtures.field(
                "VARCHAR", false, true, ""));
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        tables.put("p_drivers", EvaluationSchemaTestFixtures.table("", fields));
        return new Mschema("sample_db", tables, List.of());
    }

    private static Mschema withSamples(
            Mschema schema,
            String tableName,
            String fieldName,
            String... examples) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        for (Map.Entry<String, Mschema.TableDef> tableEntry
                : schema.tables().entrySet()) {
            Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : tableEntry.getValue().fields().entrySet()) {
                Mschema.FieldDef value = fieldEntry.getValue();
                List<String> fieldExamples =
                        tableEntry.getKey().equals(tableName)
                                && fieldEntry.getKey().equals(fieldName)
                                ? List.of(examples)
                                : List.of();
                fields.put(fieldEntry.getKey(), new Mschema.FieldDef(
                        value.type(),
                        value.primaryKey(),
                        value.nullable(),
                        value.comment(),
                        fieldExamples));
            }
            tables.put(tableEntry.getKey(), new Mschema.TableDef(
                    tableEntry.getValue().comment(), fields));
        }
        return new Mschema(schema.dbId(), tables, schema.foreignKeys());
    }
}
