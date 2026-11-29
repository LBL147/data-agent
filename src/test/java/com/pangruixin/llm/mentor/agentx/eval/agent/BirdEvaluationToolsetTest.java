package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.stereotype.Component;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.same;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class BirdEvaluationToolsetTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");

    @Test
    void exposesExactlyFourBirdToolsAndIsNotAComponent() {
        Fixture fixture = fixture();

        assertEquals(BirdEvaluationToolset.TOOL_NAMES, fixture.toolset.toolNames());
        assertEquals(4, fixture.toolset.toolCallbacks().length);
        assertFalse(BirdEvaluationToolset.class.isAnnotationPresent(Component.class));
        assertEquals(0, fixture.opens.get());
    }

    @Test
    void executeSqlDefinitionHasNoUserOrTargetParameter() {
        Fixture fixture = fixture();
        ToolCallback executeSql = callback(fixture.toolset, "executeSql");

        String inputSchema = executeSql.getToolDefinition().inputSchema();
        String description = executeSql.getToolDefinition().description();

        assertTrue(inputSchema.contains("sql"));
        assertFalse(inputSchema.contains("userId"));
        assertFalse(inputSchema.contains("targetId"));
        assertFalse(inputSchema.contains("dbId"));
        assertFalse(description.contains("userId"));
    }

    @Test
    void schemaToolsStayInsideTheBoundSnapshot() {
        Fixture fixture = fixture();

        String tables = fixture.toolset.listTables();
        String circuits = fixture.toolset.describeTables(List.of("circuits"));
        String unknown = fixture.toolset.describeTables(List.of("member"));

        assertTrue(tables.contains("circuits"));
        assertTrue(tables.contains("drivers"));
        assertFalse(tables.contains("member"));
        assertTrue(circuits.contains("circuitId"));
        assertTrue(unknown.contains("未找到匹配的表"));
        assertEquals(0, fixture.opens.get());
    }

    @Test
    void bindsStudentClubSnapshotToItsOwnTarget() {
        Fixture fixture = fixture(EvaluationTestFixtures.studentClubTarget());

        String tables = fixture.toolset.listTables();
        String member = fixture.toolset.describeTables(List.of("member"));
        String unknown = fixture.toolset.describeTables(List.of("circuits"));

        assertEquals(
                "bird-mini-dev/student_club",
                fixture.snapshot.context().targetId());
        assertEquals("student_club", fixture.snapshot.context().dbId());
        assertTrue(tables.contains("member"));
        assertTrue(tables.contains("event"));
        assertFalse(tables.contains("circuits"));
        assertTrue(member.contains("synthetic member"));
        assertTrue(unknown.contains("未找到匹配的表"));
        assertEquals(0, fixture.opens.get());
    }

    @Test
    void createRejectsSnapshotFromAnotherTargetBeforeOpeningDatabase() {
        Fixture fixture = fixture();
        EvaluationTarget otherTarget =
                EvaluationTestFixtures.syntheticTarget("superhero");
        EvaluationSchemaSnapshot otherSnapshot = snapshot(
                fixture.config, otherTarget);

        assertThrows(IllegalArgumentException.class, () ->
                BirdEvaluationToolset.create(
                        fixture.config,
                        otherSnapshot,
                        fixture.manager,
                        fixture.explainPrecheck,
                        fixture.queryRunner));
        assertEquals(0, fixture.opens.get());
    }

    @Test
    void validateSqlAppliesProbeLimitAndRejectsUnsafeInput() {
        Fixture fixture = fixture();

        String injected = fixture.toolset.validateSql(
                "SELECT * FROM circuits");
        String capped = fixture.toolset.validateSql(
                "SELECT * FROM circuits LIMIT 500");
        String delete = fixture.toolset.validateSql(
                "DELETE FROM circuits");
        String multi = fixture.toolset.validateSql(
                "SELECT * FROM circuits; DROP TABLE circuits");

        assertTrue(injected.contains("LIMIT 200"));
        assertTrue(capped.contains("LIMIT 200"));
        assertFalse(capped.contains("LIMIT 500"));
        assertTrue(delete.contains("校验未通过"));
        assertTrue(multi.contains("校验未通过"));
        assertEquals(0, fixture.opens.get());
    }

    @Test
    void guardRejectionDoesNotOpenTargetOrCallExplain() {
        Fixture fixture = fixture();

        String output = fixture.toolset.executeSql("DELETE FROM circuits");

        assertTrue(output.contains("已拦截（Guard）"));
        assertEquals(0, fixture.opens.get());
        verifyNoInteractions(fixture.explainPrecheck, fixture.queryRunner);
    }

    @Test
    void explainRejectionDoesNotCallJdbc() {
        Fixture fixture = fixture();
        when(fixture.explainPrecheck.check(same(fixture.dataSource), anyString()))
                .thenReturn(ExplainPrecheckService.PrecheckResult.block("探针计划过重"));

        String output = fixture.toolset.executeSql("SELECT * FROM circuits");

        assertTrue(output.contains("已拦截（EXPLAIN）"));
        assertTrue(output.contains("探针计划过重"));
        assertEquals(1, fixture.opens.get());
        verify(fixture.queryRunner, never()).execute(same(fixture.dataSource), anyString());
    }

    @Test
    void executeSqlUsesTheBoundTargetAndRendersProbePreview() {
        Fixture fixture = fixture();
        SqlResult result = SqlResult.ok(
                "SELECT circuitId FROM circuits LIMIT 200",
                List.of("circuitId"),
                List.of(new SqlResult.ColumnMeta("circuitId", "circuits", "circuitId")),
                List.of(Map.of("circuitId", 1), Map.of("circuitId", 2)),
                2,
                false,
                4);
        when(fixture.explainPrecheck.check(same(fixture.dataSource), anyString()))
                .thenReturn(ExplainPrecheckService.PrecheckResult.allow());
        when(fixture.queryRunner.execute(same(fixture.dataSource), anyString()))
                .thenReturn(result);

        String output = fixture.toolset.executeSql("SELECT circuitId FROM circuits");

        assertTrue(output.contains("target_id: bird-mini-dev/formula_1"));
        assertTrue(output.contains("db_id: formula_1"));
        assertTrue(output.contains("| circuitId |"));
        assertTrue(output.contains("| 1 |"));
        assertTrue(output.contains("不是最终 SQL 提交"));
        assertEquals(1, fixture.opens.get());
        verify(fixture.queryRunner).execute(same(fixture.dataSource), anyString());
    }

    private static ToolCallback callback(BirdEvaluationToolset toolset, String name) {
        return Arrays.stream(toolset.toolCallbacks())
                .filter(callback -> callback.getToolDefinition().name().equals(name))
                .findFirst()
                .orElseThrow();
    }

    private static Fixture fixture() {
        return fixture(EvaluationTestFixtures.formula1Target());
    }

    private static Fixture fixture(EvaluationTarget target) {
        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        EvaluationSchemaSnapshot snapshot = snapshot(config, target);
        HikariDataSource dataSource = mock(HikariDataSource.class);
        AtomicInteger opens = new AtomicInteger();
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(target),
                ignored -> {
                    opens.incrementAndGet();
                    return dataSource;
                });
        ExplainPrecheckService explainPrecheck =
                mock(ExplainPrecheckService.class);
        ReadOnlyQueryRunner queryRunner = mock(ReadOnlyQueryRunner.class);
        BirdEvaluationToolset toolset = BirdEvaluationToolset.create(
                config, snapshot, manager, explainPrecheck, queryRunner);
        return new Fixture(
                config, target, snapshot, dataSource, manager,
                explainPrecheck, queryRunner, opens, toolset);
    }

    private static EvaluationSchemaSnapshot snapshot(
            BenchmarkBirdConfig config,
            EvaluationTarget target) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        target.schema().canonicalTableNames().stream().sorted().forEach(table -> {
            String column = switch (table) {
                case "circuits" -> "circuitId";
                case "drivers" -> "driverId";
                default -> "id";
            };
            tables.put(table, new Mschema.TableDef(
                    "synthetic " + table,
                    Map.of(column, new Mschema.FieldDef(
                            "INT", true, false, "synthetic " + column,
                            List.of()))));
        });
        Mschema schema = new Mschema(target.dbId(), tables, List.of());
        return EvaluationSchemaSnapshot.of(
                EvaluationExecutionContext.of(target),
                schema,
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
    }

    private record Fixture(
            BenchmarkBirdConfig config,
            EvaluationTarget target,
            EvaluationSchemaSnapshot snapshot,
            HikariDataSource dataSource,
            EvaluationDataSourceManager manager,
            ExplainPrecheckService explainPrecheck,
            ReadOnlyQueryRunner queryRunner,
            AtomicInteger opens,
            BirdEvaluationToolset toolset) {
    }
}
