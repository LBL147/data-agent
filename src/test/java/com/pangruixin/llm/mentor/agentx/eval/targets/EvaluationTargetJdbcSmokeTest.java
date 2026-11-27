package com.pangruixin.llm.mentor.agentx.eval.targets;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class EvaluationTargetJdbcSmokeTest {

    private static final String TARGET_ID = System.getenv("BIRD_EVAL_TARGET_ID");
    private static final String JDBC_URL = System.getenv("BIRD_EVAL_JDBC_URL");
    private static final String USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String PASSWORD_FILE = System.getenv("BIRD_EVAL_DB_PASSWORD_FILE");

    private static final Set<String> EXPECTED_TABLES = Set.of(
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

    @Test
    void connectsReadOnlyAndSchemaMatches() throws Exception {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromEnvironment();
        EvaluationTarget target = registry.requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID);
        assertEquals(target, registry.requireByTargetId(TARGET_ID));
        assertEquals(EvaluationTargetRegistry.FORMULA_1_CATALOG_ID, target.schema().catalogId());
        assertEquals(EvaluationTargetRegistry.FORMULA_1_DB_ID, target.schema().schemaName());
        assertEquals(EXPECTED_TABLES, target.schema().tableMappings().keySet());
        assertFalse(target.schema().cacheKey().contains("student_club"));
        assertThrows(IllegalArgumentException.class,
                () -> registry.requireByTargetId("bird-mini-dev/dodo_agentx"));

        try (HikariDataSource dataSource = EvaluationDataSourceFactory.open(target);
             Connection connection = dataSource.getConnection()) {
            assertTrue(connection.isReadOnly(), "连接池必须提供只读连接");
            assertEquals("formula_1", scalarString(connection, "SELECT DATABASE()"));
            assertEquals("8.4.0", scalarString(connection, "SELECT VERSION()"));
            assertTrue(scalarString(connection, "SELECT CURRENT_USER()").startsWith("bird_ro@"));

            assertEquals(13, scalarInt(connection,
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE'"));
            assertEquals(94, scalarInt(connection,
                    "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE()"));
            assertEquals(19, scalarInt(connection,
                    "SELECT COUNT(*) FROM information_schema.REFERENTIAL_CONSTRAINTS "
                            + "WHERE CONSTRAINT_SCHEMA=DATABASE()"));
            Set<String> actualTables = new HashSet<>(strings(connection,
                    "SELECT TABLE_NAME FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE'"));
            assertEquals(EXPECTED_TABLES, actualTables);
            assertEquals(target.schema().tableMappings().keySet(), actualTables);

            List<String> databases = strings(connection, "SHOW DATABASES");
            assertFalse(databases.contains("dodo_agentx"), "公开目标不得看到管理库");
            assertFalse(databases.contains("student_club"), "formula_1 目标不得串入另一候选库");
        }
    }

    @Test
    void grantsAreSelectOnlyAndWriteIsDenied() throws Exception {
        assumeConfigured();
        EvaluationTarget target = EvaluationTargetRegistry.fromEnvironment()
                .requireByDbId(EvaluationTargetRegistry.FORMULA_1_DB_ID);

        try (HikariDataSource dataSource = EvaluationDataSourceFactory.open(target);
             Connection connection = dataSource.getConnection()) {
            List<String> grants = strings(connection, "SHOW GRANTS");
            assertFalse(grants.isEmpty());
            assertTrue(grants.stream().anyMatch(grant -> grant.startsWith("GRANT SELECT ON")));
            assertTrue(grants.stream().allMatch(EvaluationTargetJdbcSmokeTest::isReadOnlyGrant));

            SQLException writeDenied = assertThrows(SQLException.class,
                    () -> execute(connection,
                            "CREATE TABLE `__java_eval_write_probe` (`id` INT)"));
            assertEquals("S1009", writeDenied.getSQLState(),
                    "连接池必须先以只读保护拒绝写操作");
            assertTrue(writeDenied.getMessage().toLowerCase().contains("read-only"));

            try (Connection rawConnection = DriverManager.getConnection(
                    JDBC_URL, USER, readPassword())) {
                SQLException serverDenied = assertThrows(SQLException.class,
                        () -> execute(rawConnection,
                                "CREATE TABLE `__java_eval_write_probe` (`id` INT)"));
                assertEquals(1142, serverDenied.getErrorCode(),
                        "绕过只读标志后，数据库账号仍必须拒绝 CREATE TABLE");
            }

            assertEquals(13, scalarInt(connection,
                    "SELECT COUNT(*) FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA=DATABASE() AND TABLE_TYPE='BASE TABLE'"));

            SQLException crossDatabaseDenied = assertThrows(SQLException.class,
                    () -> scalarInt(connection, "SELECT COUNT(*) FROM `mysql`.`user`"));
            assertEquals(1142, crossDatabaseDenied.getErrorCode(),
                    "只读账号不得跨库读取 mysql.user");
        }
    }

    @Test
    void rejectsUnsafeTargetDefinitionsWithoutConnecting() {
        assertThrows(IllegalArgumentException.class,
                () -> unsafeTarget("jdbc:mysql://127.0.0.1:13306/dodo_agentx", "127.0.0.1", 13307));
        assertThrows(IllegalArgumentException.class,
                () -> unsafeTarget("jdbc:mysql://192.0.2.10:13307/formula_1", "192.0.2.10", 13307));
        assertThrows(IllegalArgumentException.class,
                () -> unsafeTarget("jdbc:mysql://127.0.0.1:13307/dodo_agentx", "127.0.0.1", 13307));
    }

    private static EvaluationTarget unsafeTarget(String jdbcUrl, String expectedHost, int expectedPort) {
        return new EvaluationTarget(
                EvaluationTargetRegistry.FORMULA_1_TARGET_ID,
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                "unsafe-test",
                jdbcUrl,
                "bird_ro",
                "unused-password",
                EvaluationTargetRegistry.FORMULA_1_DB_ID,
                expectedHost,
                expectedPort,
                EvaluationTargetRegistry.formula1Schema());
    }

    private static void assumeConfigured() {
        assumeTrue(hasText(TARGET_ID), "缺少 BIRD_EVAL_TARGET_ID");
        assumeTrue(hasText(JDBC_URL), "缺少 BIRD_EVAL_JDBC_URL");
        assumeTrue(hasText(USER), "缺少 BIRD_EVAL_DB_USER");
        assumeTrue(hasText(PASSWORD_FILE), "缺少 BIRD_EVAL_DB_PASSWORD_FILE");
        assumeTrue(Files.isReadable(Path.of(PASSWORD_FILE)),
                "BIRD_EVAL_DB_PASSWORD_FILE 不可读");
    }

    private static boolean isReadOnlyGrant(String grant) {
        return grant.startsWith("GRANT USAGE ON *.*")
                || grant.startsWith("GRANT SELECT ON `formula_1`.*");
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

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static String readPassword() throws java.io.IOException {
        return Files.readString(Path.of(PASSWORD_FILE)).trim();
    }
}
