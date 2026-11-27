package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EvaluationSchemaDescriptionIntegrationTest {

    private static final Path LOCKED_SCHEMA =
            Path.of("eval/datasets/bird/schema/mysql.json");
    private static final long LOCKED_SIZE = 76_862L;
    private static final String LOCKED_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";

    @Test
    void assemblesHashAddressedDescribedSnapshotAndRendersOnlyDescriptions() {
        BirdSchemaDescriptionCatalog catalog =
                BirdSchemaDescriptionCatalog.fromLockedFile(
                        LOCKED_SCHEMA, LOCKED_SIZE, LOCKED_SHA256);
        BirdSchemaDescription official = catalog.select("formula_1");
        Map<String, String> mappings = prefixedMappings(official);
        EvaluationExecutionContext context =
                EvaluationSchemaTestFixtures.mappedContext("formula_1", mappings);

        HikariDataSource dataSource = mock(HikariDataSource.class);
        EvaluationDataSourceManager dataSources = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(context.target()),
                ignored -> dataSource);
        MschemaIntrospector introspector = mock(MschemaIntrospector.class);
        when(introspector.readSchema(
                same(dataSource),
                eq(context.dbId()),
                isNull(),
                eq(List.of()),
                eq(false)))
                .thenReturn(physicalSchema(official, mappings));
        EvaluationSchemaService service =
                new EvaluationSchemaService(dataSources, introspector);

        EvaluationSchemaSnapshot metadataOnly = service.snapshotMetadata(context);
        EvaluationSchemaSnapshot described =
                service.snapshotMetadataWithOfficialDescriptions(context, catalog);
        EvaluationSchemaSnapshot repeated =
                service.snapshotMetadataWithOfficialDescriptions(context, catalog);

        assertEquals(EvaluationSchemaSnapshot.METADATA_ONLY_V1,
                metadataOnly.artifactPolicy());
        assertEquals(
                EvaluationSchemaSnapshot.METADATA_PLUS_OFFICIAL_DESCRIPTIONS_V1,
                described.artifactPolicy());
        assertNotEquals(metadataOnly.schemaHash(), described.schemaHash());
        assertNotEquals(metadataOnly.cacheKey(), described.cacheKey());
        assertEquals(described.schemaHash(), repeated.schemaHash());
        assertEquals(EvaluationSchemaSnapshot.METADATA_PLUS_OFFICIAL_DESCRIPTIONS_V1,
                described.cacheKey().artifactPolicy());

        Mschema schema = described.schema();
        assertFalse(schema.tables().containsKey("p_circuits"));
        assertTrue(schema.tables().containsKey("circuits"));
        assertEquals(13, schema.tables().size());
        assertEquals(93, describedFieldCount(schema));
        assertEquals("full name of circuit",
                schema.tables().get("circuits").fields().get("name").comment());
        assertEquals("VARCHAR",
                schema.tables().get("circuits").fields().get("name").type());
        assertEquals("", schema.tables().get("circuits").fields().get("alt").comment());
        assertEquals(List.of(),
                schema.tables().get("circuits").fields().get("name").examples());

        EvaluationSchemaCache cache = new EvaluationSchemaCache();
        cache.put(metadataOnly);
        cache.put(described);
        assertEquals(2, cache.size());
        assertSame(metadataOnly, cache.find(metadataOnly.cacheKey()).orElseThrow());
        assertSame(described, cache.find(described.cacheKey()).orElseThrow());

        BirdSchemaProvider provider = new BirdSchemaProvider(described);
        String output = provider.describeTables(List.of("circuits"));
        assertTrue(output.contains("full name of circuit"));
        assertTrue(output.contains("name: VARCHAR"));
        assertFalse(output.contains("example:"));
        assertFalse(output.contains("Sepang International Circuit"));
        assertFalse(output.contains("p_circuits"));
        assertFalse(output.contains("Sakila"));
        assertFalse(provider.listTables().contains("p_circuits"));
    }

    private static Map<String, String> prefixedMappings(BirdSchemaDescription official) {
        Map<String, String> mappings = new TreeMap<>();
        official.tables().keySet().forEach(
                table -> mappings.put("p_" + table, table));
        return mappings;
    }

    private static Mschema physicalSchema(
            BirdSchemaDescription official,
            Map<String, String> mappings) {
        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        for (Map.Entry<String, BirdSchemaDescription.Table> tableEntry
                : official.tables().entrySet()) {
            String canonicalName = tableEntry.getKey();
            BirdSchemaDescription.Table describedTable = tableEntry.getValue();
            String physicalName = physicalName(mappings, canonicalName);

            Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
            for (Map.Entry<String, BirdSchemaDescription.Field> fieldEntry
                    : describedTable.fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                boolean primaryKey = describedTable.primaryKey().contains(fieldName);
                fields.put(fieldName, new Mschema.FieldDef(
                        "VARCHAR",
                        primaryKey,
                        !primaryKey,
                        "",
                        List.of()));
            }
            tables.put(physicalName, new Mschema.TableDef("", fields));
        }

        List<Mschema.FkDef> foreignKeys = official.tables().values().stream()
                .flatMap(table -> table.foreignKeys().stream())
                .map(foreignKey -> new Mschema.FkDef(
                        physicalName(mappings, foreignKey.table()),
                        foreignKey.column(),
                        physicalName(mappings, foreignKey.refTable()),
                        foreignKey.refColumn()))
                .toList();
        return new Mschema("formula_1", tables, foreignKeys);
    }

    private static String physicalName(
            Map<String, String> mappings,
            String canonicalName) {
        return mappings.entrySet().stream()
                .filter(entry -> canonicalName.equals(entry.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow();
    }

    private static long describedFieldCount(Mschema schema) {
        return schema.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.comment().isBlank())
                .count();
    }
}
