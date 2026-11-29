package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryOutcome;
import com.pangruixin.llm.mentor.agentx.eval.query.EvaluationQueryService;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaService;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SensitiveFilter;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DualTargetJdbcSmokeTest {

    private static final String USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String FORMULA_1_URL =
            System.getenv("BIRD_EVAL_FORMULA1_JDBC_URL");
    private static final String FORMULA_1_PASSWORD_FILE =
            System.getenv("BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE");
    private static final String STUDENT_CLUB_URL =
            System.getenv("BIRD_EVAL_STUDENT_CLUB_JDBC_URL");
    private static final String STUDENT_CLUB_PASSWORD_FILE =
            System.getenv("BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE");

    private static final Set<String> FORMULA_1_TABLES = Set.of(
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

    private static final Set<String> STUDENT_CLUB_TABLES = Set.of(
            "event",
            "major",
            "zip_code",
            "attendance",
            "budget",
            "expense",
            "income",
            "member");

    @Test
    void dualRegistryKeepsTargetsAndSchemaKeysSeparate() {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromDualEnvironment();
        EvaluationTarget formula1 =
                registry.requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID);
        EvaluationTarget studentClub =
                registry.requireByDbId(EvaluationTargetRegistry.STUDENT_CLUB_DB_ID);

        assertEquals(EvaluationTargetRegistry.FORMULA_1_TARGET_ID, formula1.targetId());
        assertEquals(EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID, studentClub.targetId());
        assertEquals(13307, formula1.expectedPort());
        assertEquals(13308, studentClub.expectedPort());
        assertEquals(FORMULA_1_TABLES, formula1.schema().physicalTableNames());
        assertEquals(STUDENT_CLUB_TABLES, studentClub.schema().physicalTableNames());
        assertTrue(Collections.disjoint(
                formula1.schema().physicalTableNames(),
                studentClub.schema().physicalTableNames()));
        assertNotEquals(formula1.schema().cacheKey(), studentClub.schema().cacheKey());
    }

    @Test
    void realMetadataMatchesBothTargets() {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromDualEnvironment();
        EvaluationTargetResolver resolver = new EvaluationTargetResolver(registry);
        EvaluationExecutionContext formula1 = resolver.resolveFromTrustedTargetId(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID);
        EvaluationExecutionContext studentClub = resolver.resolveFromTrustedTargetId(
                EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID);

        try (EvaluationDataSourceManager manager =
                     new EvaluationDataSourceManager(registry)) {
            EvaluationSchemaService schemaService = new EvaluationSchemaService(
                    manager,
                    new MschemaIntrospector(
                            refusingMainDataSource(),
                            new SensitiveFilter(false, List.of())));

            EvaluationSchemaSnapshot formula1Snapshot =
                    schemaService.snapshotMetadata(formula1);
            EvaluationSchemaSnapshot studentClubSnapshot =
                    schemaService.snapshotMetadata(studentClub);

            assertEquals(2, manager.openPoolCount());
            System.out.println(
                    "formula_1_schema_hash=" + formula1Snapshot.schemaHash());
            System.out.println(
                    "student_club_schema_hash=" + studentClubSnapshot.schemaHash());
            assertMetadata(
                    formula1Snapshot,
                    EvaluationTargetRegistry.FORMULA_1_DB_ID,
                    FORMULA_1_TABLES,
                    94,
                    19);
            assertMetadata(
                    studentClubSnapshot,
                    EvaluationTargetRegistry.STUDENT_CLUB_DB_ID,
                    STUDENT_CLUB_TABLES,
                    48,
                    8);
            assertNotEquals(
                    formula1Snapshot.cacheKey(),
                    studentClubSnapshot.cacheKey());
            assertNotEquals(
                    formula1Snapshot.schemaHash(),
                    studentClubSnapshot.schemaHash());
        }
    }

    @Test
    void bothTargetsAreReadOnlyAndCannotCrossDatabases() throws Exception {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromDualEnvironment();

        assertReadOnlyTarget(
                registry.requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID),
                EvaluationTargetRegistry.STUDENT_CLUB_DB_ID,
                "event",
                FORMULA_1_TABLES,
                "circuits",
                72);
        assertReadOnlyTarget(
                registry.requireByDbId(EvaluationTargetRegistry.STUDENT_CLUB_DB_ID),
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                "circuits",
                STUDENT_CLUB_TABLES,
                "event",
                42);
    }

    @Test
    void alternatingAndConcurrentQueriesStayOnTheirTargets() throws Exception {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromDualEnvironment();
        EvaluationTargetResolver resolver = new EvaluationTargetResolver(registry);
        EvaluationExecutionContext formula1 = resolver.resolveFromTrustedTargetId(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID);
        EvaluationExecutionContext studentClub = resolver.resolveFromTrustedTargetId(
                EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID);

        DataSource main = refusingMainDataSource();
        SqlSafetyGuard guard = new SqlSafetyGuard(200, 3);
        ExplainPrecheckService explain = new ExplainPrecheckService(main);
        ReflectionTestUtils.setField(explain, "timeoutSeconds", 5);
        ReflectionTestUtils.setField(explain, "maxEstimatedRows", 100_000L);
        ReadOnlyQueryRunner runner = new ReadOnlyQueryRunner(main);
        ReflectionTestUtils.setField(runner, "maxRows", 200);
        ReflectionTestUtils.setField(runner, "timeoutSeconds", 30);

        try (EvaluationDataSourceManager manager =
                     new EvaluationDataSourceManager(registry)) {
            EvaluationQueryService service =
                    new EvaluationQueryService(manager, guard, explain, runner);
            String formulaSql =
                    "SELECT DATABASE() AS db_name, COUNT(*) AS row_count FROM circuits";
            String studentSql =
                    "SELECT DATABASE() AS db_name, COUNT(*) AS row_count FROM event";

            for (int i = 0; i < 3; i++) {
                assertQuery(service, formula1, formulaSql, 72);
                assertQuery(service, studentClub, studentSql, 42);
            }

            ExecutorService pool = Executors.newFixedThreadPool(2);
            try {
                Future<EvaluationQueryOutcome> formulaFuture = pool.submit(
                        () -> service.execute(formula1, formulaSql));
                Future<EvaluationQueryOutcome> studentFuture = pool.submit(
                        () -> service.execute(studentClub, studentSql));
                assertQueryResult(
                        formulaFuture.get(30, TimeUnit.SECONDS),
                        "formula_1",
                        72);
                assertQueryResult(
                        studentFuture.get(30, TimeUnit.SECONDS),
                        "student_club",
                        42);
            } finally {
                pool.shutdownNow();
            }
        }
    }

    private static void assertMetadata(
            EvaluationSchemaSnapshot snapshot,
            String expectedDb,
            Set<String> expectedTables,
            int expectedColumns,
            int expectedForeignKeys) {
        Mschema schema = snapshot.schema();
        assertEquals(expectedDb, schema.dbId());
        assertEquals(expectedTables, schema.tables().keySet());
        assertEquals(expectedColumns, schema.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum());
        assertEquals(expectedForeignKeys, schema.foreignKeys().size());
        assertEquals(64, snapshot.schemaHash().length());
    }

    private static void assertReadOnlyTarget(
            EvaluationTarget target,
            String otherDb,
            String otherTable,
            Set<String> expectedTables,
            String countTable,
            int expectedCount) throws Exception {
        try (HikariDataSource dataSource = EvaluationDataSourceFactory.open(target);
             Connection connection = dataSource.getConnection()) {
            assertTrue(connection.isReadOnly());
            assertEquals(target.dbId(), scalarString(connection, "SELECT DATABASE()"));
            assertEquals("8.4.0", scalarString(connection, "SELECT VERSION()"));
            assertTrue(scalarString(connection, "SELECT CURRENT_USER()")
                    .startsWith("bird_ro@"));

            Set<String> actualTables = new HashSet<>(strings(
                    connection,
                    "SELECT TABLE_NAME FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE'"));
            assertEquals(expectedTables, actualTables);
            assertEquals(expectedCount, scalarInt(
                    connection,
                    "SELECT COUNT(*) FROM `" + countTable + "`"));

            List<String> databases = strings(connection, "SHOW DATABASES");
            assertTrue(databases.contains(target.dbId()));
            assertFalse(databases.contains(otherDb));
            assertFalse(databases.contains("dodo_agentx"));

            SQLException clientDenied = assertThrows(
                    SQLException.class,
                    () -> execute(
                            connection,
                            "CREATE TABLE `__java_eval_write_probe` (`id` INT)"));
            assertEquals("S1009", clientDenied.getSQLState());
            assertTrue(clientDenied.getMessage().toLowerCase().contains("read-only"));

            try (Connection rawConnection = DriverManager.getConnection(
                    target.jdbcUrl(), target.username(), readPassword(target))) {
                SQLException serverDenied = assertThrows(
                        SQLException.class,
                        () -> execute(
                                rawConnection,
                                "CREATE TABLE `__java_eval_write_probe` (`id` INT)"));
                assertEquals(1142, serverDenied.getErrorCode());

                SQLException crossTargetDenied = assertThrows(
                        SQLException.class,
                        () -> scalarInt(
                                rawConnection,
                                "SELECT COUNT(*) FROM `" + otherDb
                                        + "`.`" + otherTable + "`"));
                assertEquals(1142, crossTargetDenied.getErrorCode());

                SQLException managementDenied = assertThrows(
                        SQLException.class,
                        () -> scalarInt(
                                rawConnection,
                                "SELECT COUNT(*) FROM `mysql`.`user`"));
                assertEquals(1142, managementDenied.getErrorCode());
            }

            assertEquals(0, scalarInt(
                    connection,
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() "
                            + "AND TABLE_NAME='__java_eval_write_probe'"));
        }
    }

    private static void assertQuery(
            EvaluationQueryService service,
            EvaluationExecutionContext context,
            String sql,
            int expectedCount) {
        assertQueryResult(
                service.execute(context, sql),
                context.dbId(),
                expectedCount);
    }

    private static void assertQueryResult(
            EvaluationQueryOutcome outcome,
            String expectedDb,
            int expectedCount) {
        assertTrue(outcome.guardPassed());
        assertTrue(outcome.explainAllowed());
        assertTrue(outcome.executed());
        SqlResult result = outcome.result();
        assertTrue(result.success());
        assertEquals(1, result.rows().size());
        Map<String, Object> row = result.rows().get(0);
        assertEquals(expectedDb, String.valueOf(row.get("db_name")));
        Number count = (Number) row.get("row_count");
        assertEquals(expectedCount, count.intValue());
    }

    private static DataSource refusingMainDataSource() {
        DataSource main = mock(DataSource.class);
        try {
            when(main.getConnection())
                    .thenThrow(new SQLException("主 DataSource 不应被评测链路访问"));
        } catch (SQLException ex) {
            throw new IllegalStateException(ex);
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

    private static void execute(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static String readPassword(EvaluationTarget target) {
        try {
            return Files.readString(
                    Path.of(target.passwordFile()),
                    StandardCharsets.UTF_8).trim();
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "无法读取只读密码文件：" + target.targetId(), ex);
        }
    }

    private static void assumeConfigured() {
        assumeTrue(hasText(USER) && "bird_ro".equals(USER.trim()),
                "缺少只读账号 BIRD_EVAL_DB_USER=bird_ro");
        assumeTrue(hasText(FORMULA_1_URL),
                "缺少 BIRD_EVAL_FORMULA1_JDBC_URL");
        assumeTrue(hasText(FORMULA_1_PASSWORD_FILE)
                        && Files.isReadable(Path.of(FORMULA_1_PASSWORD_FILE)),
                "BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE 不可读");
        assumeTrue(hasText(STUDENT_CLUB_URL),
                "缺少 BIRD_EVAL_STUDENT_CLUB_JDBC_URL");
        assumeTrue(hasText(STUDENT_CLUB_PASSWORD_FILE)
                        && Files.isReadable(Path.of(STUDENT_CLUB_PASSWORD_FILE)),
                "BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE 不可读");
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
