package com.pangruixin.llm.mentor.agentx.eval.query;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaService;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetResolver;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SensitiveFilter;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class Formula1PipelineSmokeTest {

    private static final String TARGET_ID = System.getenv("BIRD_EVAL_TARGET_ID");
    private static final String JDBC_URL = System.getenv("BIRD_EVAL_JDBC_URL");
    private static final String USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String PASSWORD_FILE = System.getenv("BIRD_EVAL_DB_PASSWORD_FILE");

    @Test
    void introspectionUsesOnlyTheTargetDataSource() {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromEnvironment();
        EvaluationTarget target = registry.requireByTargetId(TARGET_ID);
        EvaluationExecutionContext context =
                new EvaluationTargetResolver(registry).resolveFromTrustedTargetId(TARGET_ID);

        try (EvaluationDataSourceManager manager = new EvaluationDataSourceManager(registry)) {
            MschemaIntrospector introspector = new MschemaIntrospector(
                    refusingMainDataSource(),
                    new SensitiveFilter(false, List.of()));
            EvaluationSchemaService schemaService =
                    new EvaluationSchemaService(manager, introspector);

            Mschema schema = schemaService.introspectMetadata(context);

            assertEquals("formula_1", schema.dbId());
            assertEquals(target.schema().physicalTableNames(), schema.tables().keySet());
            assertEquals(13, schema.tables().size());
            assertEquals(94, schema.tables().values().stream()
                    .mapToInt(table -> table.fields().size())
                    .sum());
            assertEquals(19, schema.foreignKeys().size());
            assertTrue(schema.tables().values().stream()
                    .flatMap(table -> table.fields().values().stream())
                    .allMatch(field -> field.examples().isEmpty()));
        }
    }

    @Test
    void queryPipelineRunsExplainAndJdbcOnTheTarget() {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromEnvironment();
        EvaluationExecutionContext context =
                new EvaluationTargetResolver(registry).resolveFromTrustedTargetId(TARGET_ID);
        DataSource main = refusingMainDataSource();
        SqlSafetyGuard guard = new SqlSafetyGuard(200, 3);
        ExplainPrecheckService explain = new ExplainPrecheckService(main);
        ReflectionTestUtils.setField(explain, "timeoutSeconds", 5);
        ReflectionTestUtils.setField(explain, "maxEstimatedRows", 100_000L);
        ReadOnlyQueryRunner runner = new ReadOnlyQueryRunner(main);
        ReflectionTestUtils.setField(runner, "maxRows", 200);
        ReflectionTestUtils.setField(runner, "timeoutSeconds", 30);

        try (EvaluationDataSourceManager manager = new EvaluationDataSourceManager(registry)) {
            EvaluationQueryService service =
                    new EvaluationQueryService(manager, guard, explain, runner);

            EvaluationQueryOutcome environment = service.execute(
                    context,
                    "SELECT DATABASE() AS db_name, CURRENT_USER() AS db_user, "
                            + "VERSION() AS db_version");
            assertTrue(environment.explainAllowed());
            assertTrue(environment.executed());
            assertTrue(environment.result().success());
            Map<String, Object> environmentRow = environment.result().rows().get(0);
            assertEquals("formula_1", String.valueOf(environmentRow.get("db_name")));
            assertTrue(String.valueOf(environmentRow.get("db_user")).startsWith("bird_ro@"));
            assertEquals("8.4.0", String.valueOf(environmentRow.get("db_version")));

            EvaluationQueryOutcome circuits = service.execute(
                    context, "SELECT COUNT(*) AS circuit_count FROM circuits");
            assertTrue(circuits.explainAllowed());
            assertTrue(circuits.executed());
            assertTrue(circuits.result().success());
            Number count = (Number) circuits.result().rows().get(0).get("circuit_count");
            assertTrue(count.longValue() > 0);
        }
    }

    @Test
    void targetConnectionExcludesManagementAndOtherBenchmarkDatabases() throws Exception {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromEnvironment();
        EvaluationExecutionContext context =
                new EvaluationTargetResolver(registry).resolveFromTrustedTargetId(TARGET_ID);

        try (EvaluationDataSourceManager manager = new EvaluationDataSourceManager(registry);
             Connection connection = manager.acquire(context).getConnection()) {
            assertTrue(connection.isReadOnly());
            assertEquals("formula_1", scalarString(connection, "SELECT DATABASE()"));

            List<String> databases = strings(connection, "SHOW DATABASES");
            assertFalse(databases.contains("dodo_agentx"));
            assertFalse(databases.contains("student_club"));

            SQLException denied = assertThrows(SQLException.class,
                    () -> scalarInt(connection, "SELECT COUNT(*) FROM mysql.user"));
            assertEquals(1142, denied.getErrorCode());
        }
    }

    private static DataSource refusingMainDataSource() {
        DataSource main = mock(DataSource.class);
        try {
            when(main.getConnection())
                    .thenThrow(new SQLException("主 DataSource 不应被评测链路访问"));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
        return main;
    }

    private static String scalarString(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new SQLException("查询没有返回结果");
            }
            return resultSet.getString(1);
        }
    }

    private static int scalarInt(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new SQLException("查询没有返回结果");
            }
            return resultSet.getInt(1);
        }
    }

    private static List<String> strings(Connection connection, String sql) throws SQLException {
        List<String> values = new ArrayList<>();
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                values.add(resultSet.getString(1));
            }
        }
        return values;
    }

    private static void assumeConfigured() {
        assumeTrue(hasText(TARGET_ID), "缺少 BIRD_EVAL_TARGET_ID");
        assumeTrue(hasText(JDBC_URL), "缺少 BIRD_EVAL_JDBC_URL");
        assumeTrue(hasText(USER), "缺少 BIRD_EVAL_DB_USER");
        assumeTrue(hasText(PASSWORD_FILE), "缺少 BIRD_EVAL_DB_PASSWORD_FILE");
        assumeTrue(Files.isReadable(Path.of(PASSWORD_FILE)),
                "BIRD_EVAL_DB_PASSWORD_FILE 不可读");
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
