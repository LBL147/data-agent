package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Locks the prompt-facing boundary of a BIRD schema snapshot.
 *
 * <p>The fixture is synthetic and in-memory. This test does not prove that a
 * production Agent has been wired to the evaluation provider, nor that the
 * business MSchema sample path is safe.</p>
 */
class BirdPromptIsolationContractTest {

    private static final List<String> FORMULA_1_TABLES = List.of(
            "circuits",
            "constructorResults",
            "constructorStandings",
            "constructors",
            "driverStandings",
            "drivers",
            "lapTimes",
            "pitStops",
            "qualifying",
            "races",
            "results",
            "seasons",
            "status");

    private static final List<String> BUSINESS_WORD_ROOTS = List.of(
            "sakila",
            "film",
            "rental",
            "payment",
            "staff",
            "store");

    @Test
    void exposesOnlyTheBoundFormulaOneTables() {
        Fixture fixture = fixture();

        String output = fixture.provider.listTables();

        assertEquals(FORMULA_1_TABLES.stream().sorted().toList(),
                List.copyOf(fixture.snapshot.schema().tables().keySet()));
        assertTrue(output.contains("【DB_ID】 formula_1"));
        assertTrue(output.contains("当前数据库共 13 个表"));
        for (String table : FORMULA_1_TABLES) {
            assertTrue(hasTableListLine(output, table),
                    () -> "listTables 缺少目标表：" + table);
        }
        assertFalse(output.contains("agentx_"), "不得出现管理表前缀");
        assertFalse(output.contains("sys_"), "不得出现系统表前缀");
        assertFalse(output.contains("user_profile"), "不得出现业务用户表");
        assertFalse(containsBusinessWordRoot(output), "不得出现 Sakila 业务词根");
    }

    @Test
    void describesOnlyMetadataFromTheBoundSnapshot() {
        Fixture fixture = fixture();

        String output = fixture.provider.describeTables(
                List.of("circuits", "drivers", "status"));

        assertTrue(output.contains("# circuits"));
        assertTrue(output.contains(
                "(name: VARCHAR(256), NOT NULL, synthetic circuit label, "
                        + "Examples: [Synthetic Circuit A, Synthetic Circuit B])"));
        assertTrue(output.contains(
                "(surname: VARCHAR(256), NOT NULL, synthetic driver surname, "
                        + "Examples: [Synthetic Driver One])"));
        assertTrue(output.contains(
                "(status: VARCHAR(256), NOT NULL, synthetic status label, "
                        + "Examples: [Synthetic Status])"));
        assertFalse(output.contains("p_circuits"));
        assertFalse(output.contains("agentx_"));
        assertFalse(containsBusinessWordRoot(output));
    }

    @Test
    void rejectsManagementAndUnknownTablesWithoutLeakingTargetDetails() {
        Fixture fixture = fixture();

        String output = fixture.provider.describeTables(List.of(
                "agentx_session",
                "agentx_trace",
                "sys_user",
                "user_profile",
                "unknown_table"));

        assertTrue(output.contains("未找到匹配的表：agentx_session, agentx_trace"));
        assertTrue(output.contains("sys_user, user_profile, unknown_table"));
        assertFalse(output.contains("# circuits"), "拒绝结果不得附带目标表内容");
        assertFalse(output.contains("name: VARCHAR"), "拒绝结果不得附带字段定义");
        assertFalse(output.contains("Examples:"), "拒绝结果不得附带样例值");
    }

    @Test
    void reportsMissingTablesWhenTargetAndManagementTableAreMixed() {
        Fixture fixture = fixture();

        String output = fixture.provider.describeTables(
                List.of("circuits, agentx_session"));

        assertTrue(output.contains("# circuits"));
        assertTrue(output.contains("⚠ 未找到的表：agentx_session"));
        assertFalse(output.lines().anyMatch(
                        line -> line.startsWith("# agentx_session")),
                "不得渲染管理表内容");
        assertFalse(output.contains("agentx_session\n["),
                "不得渲染管理表字段块");
    }

    private static Fixture fixture() {
        EvaluationExecutionContext context =
                EvaluationSchemaTestFixtures.formula1Context();

        Map<String, Mschema.FieldDef> circuitFields = new LinkedHashMap<>();
        circuitFields.put("circuitId", EvaluationSchemaTestFixtures.field(
                "INT", true, false, "synthetic circuit identifier"));
        circuitFields.put("name", EvaluationSchemaTestFixtures.field(
                "VARCHAR(256)",
                false,
                false,
                "synthetic circuit label",
                "Synthetic Circuit A",
                "Synthetic Circuit B"));

        Map<String, Mschema.FieldDef> driverFields = new LinkedHashMap<>();
        driverFields.put("driverId", EvaluationSchemaTestFixtures.field(
                "INT", true, false, "synthetic driver identifier"));
        driverFields.put("surname", EvaluationSchemaTestFixtures.field(
                "VARCHAR(256)",
                false,
                false,
                "synthetic driver surname",
                "Synthetic Driver One"));

        Map<String, Mschema.FieldDef> statusFields = new LinkedHashMap<>();
        statusFields.put("statusId", EvaluationSchemaTestFixtures.field(
                "INT", true, false, "synthetic status identifier"));
        statusFields.put("status", EvaluationSchemaTestFixtures.field(
                "VARCHAR(256)",
                false,
                false,
                "synthetic status label",
                "Synthetic Status"));

        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        tables.put("circuits", EvaluationSchemaTestFixtures.table(
                "synthetic circuits table", circuitFields));
        tables.put("drivers", EvaluationSchemaTestFixtures.table(
                "synthetic drivers table", driverFields));
        tables.put("status", EvaluationSchemaTestFixtures.table(
                "synthetic status table", statusFields));
        FORMULA_1_TABLES.stream()
                .filter(table -> !tables.containsKey(table))
                .forEach(table -> tables.put(table,
                        EvaluationSchemaTestFixtures.table("", Map.of())));

        Mschema schema = new Mschema(context.dbId(), tables, List.of());
        EvaluationSchemaSnapshot snapshot = EvaluationSchemaSnapshot.of(
                context,
                schema,
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
        return new Fixture(snapshot, new BirdSchemaProvider(snapshot));
    }

    private static boolean containsBusinessWordRoot(String output) {
        String normalized = output.toLowerCase(Locale.ROOT);
        return BUSINESS_WORD_ROOTS.stream().anyMatch(normalized::contains);
    }

    private static boolean hasTableListLine(String output, String table) {
        return output.lines().anyMatch(line ->
                line.equals("- " + table)
                        || line.startsWith("- " + table + "（")
                        || line.startsWith("- " + table + " →"));
    }

    private record Fixture(
            EvaluationSchemaSnapshot snapshot,
            BirdSchemaProvider provider) {
    }
}
