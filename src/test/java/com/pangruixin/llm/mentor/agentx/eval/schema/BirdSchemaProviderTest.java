package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdSchemaProviderTest {

    @Test
    void listsOnlyCanonicalTablesFromBoundSnapshot() {
        Fixture fixture = fixture();

        String output = fixture.provider.listTables();

        assertTrue(output.contains("drivers"));
        assertTrue(output.contains("results"));
        assertFalse(output.contains("p_drivers"));
        assertFalse(output.contains("p_results"));
        assertFalse(output.contains("Sakila"));
    }

    @Test
    void describesColumnsKeysCommentsExamplesAndForeignKeys() {
        Fixture fixture = fixture();

        String output = fixture.provider.describeTables(List.of("drivers", "results"));

        assertTrue(output.contains("driver_id: INT, Primary Key, NOT NULL"));
        assertTrue(output.contains("forename: VARCHAR, first name, Examples: [Lewis, Max]"));
        assertTrue(output.contains("results.driver_id = drivers.driver_id"));
        assertFalse(output.contains("p_drivers"));
    }

    @Test
    void supportsCommaSeparatedInputAndReportsMissingTables() {
        Fixture fixture = fixture();

        String output = fixture.provider.describeTables(List.of("drivers, unknown"));

        assertTrue(output.contains("drivers"));
        assertTrue(output.contains("⚠ 未找到的表：unknown"));
        assertEquals(
                "tableNames 为空。请传入具体表名，或先调 listTables 查看可用的表。",
                fixture.provider.describeTables(List.of()));
        assertTrue(fixture.provider.describeTables(List.of("unknown"))
                .contains("未找到匹配的表"));
    }

    @Test
    void exposesTheExactSnapshotUsedForRendering() {
        Fixture fixture = fixture();

        assertSame(fixture.snapshot, fixture.provider.snapshot());
        assertEquals(EvaluationSchemaSnapshot.METADATA_ONLY_V1,
                fixture.provider.snapshot().artifactPolicy());
    }

    private static Fixture fixture() {
        Map<String, String> mapping = new LinkedHashMap<>();
        mapping.put("p_drivers", "drivers");
        mapping.put("p_results", "results");
        EvaluationExecutionContext context =
                EvaluationSchemaTestFixtures.mappedContext("sample_db", mapping);

        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driver_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));
        driverFields.put("forename", EvaluationSchemaTestFixtures.field(
                "VARCHAR", false, true, "first name", "Lewis", "Max"));
        Map<String, Mschema.FieldDef> resultFields = new LinkedHashMap<>();
        resultFields.put("result_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));
        resultFields.put("driver_id",
                EvaluationSchemaTestFixtures.field("INT", true, false, ""));

        Map<String, Mschema.TableDef> physicalTables = new LinkedHashMap<>();
        physicalTables.put("p_drivers",
                EvaluationSchemaTestFixtures.table("Drivers", driverFields));
        physicalTables.put("p_results",
                EvaluationSchemaTestFixtures.table("Results", resultFields));
        Mschema physical = new Mschema(
                "sample_db",
                physicalTables,
                List.of(new Mschema.FkDef(
                        "p_results", "driver_id", "p_drivers", "driver_id")));
        Mschema canonical = EvaluationSchemaMapper.toCanonical(context, physical);
        EvaluationSchemaSnapshot snapshot = EvaluationSchemaSnapshot.of(
                context, canonical, EvaluationSchemaSnapshot.METADATA_ONLY_V1);
        return new Fixture(snapshot, new BirdSchemaProvider(snapshot));
    }

    private record Fixture(
            EvaluationSchemaSnapshot snapshot,
            BirdSchemaProvider provider) {
    }
}
