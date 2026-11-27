package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetResolver;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.pangruixin.llm.mentor.agentx.service.SensitiveFilter;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class Formula1SchemaParityJdbcSmokeTest {

    private static final String TARGET_ID = System.getenv("BIRD_EVAL_TARGET_ID");
    private static final String JDBC_URL = System.getenv("BIRD_EVAL_JDBC_URL");
    private static final String USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String PASSWORD_FILE = System.getenv("BIRD_EVAL_DB_PASSWORD_FILE");

    private static final Path LOCKED_SCHEMA =
            Path.of("eval/datasets/bird/schema/mysql.json");
    private static final long LOCKED_SIZE = 76_862L;
    private static final String LOCKED_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";

    @Test
    void actualTypesAndRelationshipsMatchLockedOfficialSchema() throws Exception {
        assumeConfigured();
        EvaluationTargetRegistry registry = EvaluationTargetRegistry.fromEnvironment();
        EvaluationExecutionContext context =
                new EvaluationTargetResolver(registry).resolveFromTrustedTargetId(TARGET_ID);
        BirdSchemaDescriptionCatalog catalog =
                BirdSchemaDescriptionCatalog.fromLockedFile(
                        LOCKED_SCHEMA, LOCKED_SIZE, LOCKED_SHA256);
        BirdSchemaDescription official = catalog.select(context.dbId());

        try (EvaluationDataSourceManager manager = new EvaluationDataSourceManager(registry)) {
            MschemaIntrospector introspector = new MschemaIntrospector(
                    refusingMainDataSource(),
                    new SensitiveFilter(false, List.of()));
            EvaluationSchemaService schemaService =
                    new EvaluationSchemaService(manager, introspector);

            EvaluationSchemaSnapshot snapshot =
                    schemaService.snapshotMetadataWithOfficialDescriptions(context, catalog);
            Mschema schema = snapshot.schema();

            assertEquals(13, schema.tables().size());
            assertEquals(94, fieldCount(schema));
            assertEquals(19, schema.foreignKeys().size());
            assertEquals(93, describedFieldCount(schema));
            assertEquals(official.tables().keySet(), schema.tables().keySet());
            assertEquals("", schema.tables().get("circuits").fields().get("alt").comment());
            assertTrue(schema.tables().values().stream()
                    .flatMap(table -> table.fields().values().stream())
                    .allMatch(field -> field.examples().isEmpty()));
            assertPrimaryKeys(official, schema);
            assertForeignKeys(official, schema);

            try (Connection connection = manager.acquire(context).getConnection()) {
                assertTrue(connection.isReadOnly());
                assertEquals("formula_1", scalarString(connection, "SELECT DATABASE()"));
                assertTrue(scalarString(connection, "SELECT CURRENT_USER()")
                        .startsWith("bird_ro@"));
                assertEquals("8.4.0", scalarString(connection, "SELECT VERSION()"));

                Map<String, ColumnObservation> actualColumns = readColumns(connection);
                assertEquals(94, actualColumns.size());
                assertColumnTypes(official, actualColumns);
                assertTypeDistribution(actualColumns);

                Map<String, Long> nullable = groupCount(
                        actualColumns,
                        ColumnObservation::nullable);
                Map<String, Long> columnKeys = groupCount(
                        actualColumns,
                        ColumnObservation::columnKey);
                System.out.printf(
                        "[step-5.3a] schemaHash=%s tables=%d columns=%d "
                                + "foreignKeys=%d descriptions=%d types=%s "
                                + "nullable=%s columnKeys=%s%n",
                        snapshot.schemaHash(),
                        schema.tables().size(),
                        actualColumns.size(),
                        schema.foreignKeys().size(),
                        describedFieldCount(schema),
                        typeDistribution(actualColumns),
                        nullable,
                        columnKeys);
            }
        }
    }

    private static void assertPrimaryKeys(
            BirdSchemaDescription official,
            Mschema actual) {
        for (Map.Entry<String, BirdSchemaDescription.Table> entry
                : official.tables().entrySet()) {
            String tableName = entry.getKey();
            Set<String> actualPrimaryKey = actual.tables().get(tableName).fields()
                    .entrySet().stream()
                    .filter(field -> field.getValue().primaryKey())
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toSet());
            assertEquals(entry.getValue().primaryKey(), actualPrimaryKey,
                    "主键不一致：" + tableName);
        }
    }

    private static void assertForeignKeys(
            BirdSchemaDescription official,
            Mschema actual) {
        Set<Mschema.FkDef> expected = official.tables().values().stream()
                .flatMap(table -> table.foreignKeys().stream())
                .collect(Collectors.toSet());
        assertEquals(expected, Set.copyOf(actual.foreignKeys()));
    }

    private static void assertColumnTypes(
            BirdSchemaDescription official,
            Map<String, ColumnObservation> actualColumns) {
        List<String> mismatches = new ArrayList<>();
        for (Map.Entry<String, BirdSchemaDescription.Table> tableEntry
                : official.tables().entrySet()) {
            String tableName = tableEntry.getKey();
            for (Map.Entry<String, BirdSchemaDescription.Field> fieldEntry
                    : tableEntry.getValue().fields().entrySet()) {
                String columnName = fieldEntry.getKey();
                String key = columnKey(tableName, columnName);
                ColumnObservation actual = actualColumns.get(key);
                if (actual == null) {
                    mismatches.add(key + "：真实库缺少该列");
                    continue;
                }
                String expectedType = normalizeType(fieldEntry.getValue().type());
                String actualType = normalizeType(actual.columnType());
                if (!expectedType.equals(actualType)) {
                    mismatches.add(key + "：official=" + expectedType
                            + ", actual=" + actualType);
                }
            }
        }
        assertTrue(mismatches.isEmpty(),
                () -> "COLUMN_TYPE 与官方 Schema 不一致：" + mismatches);
    }

    private static void assertTypeDistribution(
            Map<String, ColumnObservation> actualColumns) {
        Map<String, Long> expected = new TreeMap<>(Map.of(
                "date", 2L,
                "double", 6L,
                "int", 53L,
                "text", 17L,
                "varchar(256)", 16L));
        assertEquals(expected, typeDistribution(actualColumns));
    }

    private static Map<String, ColumnObservation> readColumns(Connection connection)
            throws SQLException {
        Map<String, ColumnObservation> columns = new LinkedHashMap<>();
        String sql = "SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE, "
                + "IS_NULLABLE, COLUMN_KEY "
                + "FROM information_schema.COLUMNS "
                + "WHERE TABLE_SCHEMA=DATABASE() "
                + "ORDER BY TABLE_NAME, ORDINAL_POSITION";
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next()) {
                String table = resultSet.getString("TABLE_NAME");
                String column = resultSet.getString("COLUMN_NAME");
                columns.put(columnKey(table, column), new ColumnObservation(
                        table,
                        column,
                        resultSet.getString("COLUMN_TYPE"),
                        resultSet.getString("IS_NULLABLE"),
                        resultSet.getString("COLUMN_KEY")));
            }
        }
        return columns;
    }

    private static Map<String, Long> typeDistribution(
            Map<String, ColumnObservation> columns) {
        return columns.values().stream().collect(Collectors.groupingBy(
                observation -> normalizeType(observation.columnType()),
                TreeMap::new,
                Collectors.counting()));
    }

    private static Map<String, Long> groupCount(
            Map<String, ColumnObservation> columns,
            java.util.function.Function<ColumnObservation, String> classifier) {
        return columns.values().stream().collect(Collectors.groupingBy(
                classifier,
                TreeMap::new,
                Collectors.counting()));
    }

    private static int fieldCount(Mschema schema) {
        return schema.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum();
    }

    private static int describedFieldCount(Mschema schema) {
        return (int) schema.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.comment().isBlank())
                .count();
    }

    private static String normalizeType(String type) {
        return type.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    private static String columnKey(String table, String column) {
        return table + "." + column;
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

    private record ColumnObservation(
            String table,
            String column,
            String columnType,
            String nullable,
            String columnKey) {
    }
}
