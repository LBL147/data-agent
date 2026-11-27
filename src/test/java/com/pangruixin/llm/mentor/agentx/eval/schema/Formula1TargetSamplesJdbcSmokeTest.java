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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class Formula1TargetSamplesJdbcSmokeTest {

    private static final String TARGET_ID = System.getenv("BIRD_EVAL_TARGET_ID");
    private static final String JDBC_URL = System.getenv("BIRD_EVAL_JDBC_URL");
    private static final String USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String PASSWORD_FILE = System.getenv("BIRD_EVAL_DB_PASSWORD_FILE");

    private static final Path LOCKED_SCHEMA =
            Path.of("eval/datasets/bird/schema/mysql.json");
    private static final long LOCKED_SIZE = 76_862L;
    private static final String LOCKED_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";

    private static final Set<String> TEXT_TYPES = Set.of(
            "VARCHAR", "CHAR", "ENUM", "SET", "TINYTEXT", "TEXT", "MEDIUMTEXT");

    private static final List<ColumnRef> PROVENANCE_COLUMNS = List.of(
            new ColumnRef("circuits", "name"),
            new ColumnRef("constructors", "name"),
            new ColumnRef("drivers", "surname"),
            new ColumnRef("status", "status"));

    @Test
    void collectsBoundedSamplesFromRealFormula1Target() throws Exception {
        assumeConfigured();
        long started = System.nanoTime();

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

            EvaluationSchemaSnapshot metadataOnly =
                    schemaService.snapshotMetadata(context);
            EvaluationSchemaSnapshot described =
                    schemaService.snapshotMetadataWithOfficialDescriptions(context, catalog);
            EvaluationSchemaSnapshot combined =
                    schemaService.snapshotMetadataWithOfficialDescriptionsAndTargetSamples(
                            context,
                            catalog,
                            EvaluationSamplePolicy.DEFAULT,
                            new EvaluationSchemaSampleCollector());
            Mschema schema = combined.schema();

            assertEquals(
                    EvaluationSchemaSnapshot
                            .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1,
                    combined.artifactPolicy());
            assertEquals(13, schema.tables().size());
            assertEquals(94, fieldCount(schema));
            assertEquals(19, schema.foreignKeys().size());
            assertEquals(93, describedFieldCount(schema));
            assertEquals(official.tables().keySet(), schema.tables().keySet());
            assertEquals("", schema.tables().get("circuits").fields().get("alt").comment());
            assertNotEquals(metadataOnly.schemaHash(), described.schemaHash());
            assertNotEquals(described.schemaHash(), combined.schemaHash());
            assertNotEquals(metadataOnly.schemaHash(), combined.schemaHash());
            assertNotEquals(described.cacheKey(), combined.cacheKey());

            SampleAudit audit = auditSamples(schema);
            assertEquals(33, audit.eligibleColumns(),
                    "文本类候选列数量应来自锁定 Schema：text 17 + varchar(256) 16");
            assertEquals(0, audit.nonTextSampleValues(), "非文本字段不应出现样例");
            assertEquals(0, audit.blankSampleValues(), "样例不应包含空白值");
            assertEquals(0, audit.controlCharacterSampleValues(), "样例不应包含控制/换行字符");
            assertEquals(0, audit.unsortedOrDuplicateColumns(), "样例应去重并稳定排序");
            assertTrue(audit.sampledColumns() >= 10,
                    () -> "有样例的列过少：" + audit.sampledColumns());
            assertTrue(audit.totalValues() >= 20,
                    () -> "样例总数过少：" + audit.totalValues());
            assertTrue(audit.maxValuesPerColumn() <= 3,
                    () -> "单列样例超预算：" + audit.maxValuesPerColumn());
            assertTrue(audit.totalValues() <= 120,
                    () -> "全库样例超预算：" + audit.totalValues());
            assertTrue(audit.maxCodePoints() <= 30,
                    () -> "单值长度超预算：" + audit.maxCodePoints());

            for (ColumnRef column : PROVENANCE_COLUMNS) {
                List<String> actual = schema.tables().get(column.table())
                        .fields().get(column.column()).examples();
                assertFalse(actual.isEmpty(),
                        () -> "指定列没有样例：" + column.table() + "." + column.column());
            }

            try (Connection connection = manager.acquire(context).getConnection()) {
                assertTrue(connection.isReadOnly());
                assertEquals("formula_1", scalarString(connection, "SELECT DATABASE()"));
                assertTrue(scalarString(connection, "SELECT CURRENT_USER()")
                        .startsWith("bird_ro@"));
                assertEquals("8.4.0", scalarString(connection, "SELECT VERSION()"));

                for (ColumnRef column : PROVENANCE_COLUMNS) {
                    List<String> actual = schema.tables().get(column.table())
                            .fields().get(column.column()).examples();
                    List<String> direct = directSamples(
                            connection,
                            context.dbId(),
                            column,
                            EvaluationSamplePolicy.DEFAULT);
                    assertTrue(direct.equals(actual),
                            () -> "样例来源不一致：" + column.table() + "." + column.column()
                                    + " directCount=" + direct.size()
                                    + " actualCount=" + actual.size());
                }
            }

            EvaluationSchemaCache cache = new EvaluationSchemaCache();
            cache.put(combined);
            assertSame(combined, cache.find(combined.cacheKey()).orElseThrow());

            String providerOutput = new BirdSchemaProvider(combined)
                    .describeTables(List.of("circuits", "drivers", "status"));
            assertTrue(providerOutput.contains("Examples: ["),
                    "Provider 应渲染受控样例");
            assertTrue(providerOutput.contains("full name of circuit"),
                    "Provider 应保留官方字段描述");
            assertFalse(providerOutput.isBlank());

            long elapsedMs = (System.nanoTime() - started) / 1_000_000L;
            System.out.printf(
                    "[step-5.3b2] schemaHash=%s tables=%d columns=%d foreignKeys=%d "
                            + "descriptions=%d eligibleColumns=%d sampledColumns=%d "
                            + "totalValues=%d maxValuesPerColumn=%d maxCodePoints=%d "
                            + "elapsedMs=%d%n",
                    combined.schemaHash(),
                    schema.tables().size(),
                    fieldCount(schema),
                    schema.foreignKeys().size(),
                    describedFieldCount(schema),
                    audit.eligibleColumns(),
                    audit.sampledColumns(),
                    audit.totalValues(),
                    audit.maxValuesPerColumn(),
                    audit.maxCodePoints(),
                    elapsedMs);
        }
    }

    private static SampleAudit auditSamples(Mschema schema) {
        int eligibleColumns = 0;
        int sampledColumns = 0;
        int totalValues = 0;
        int maxValuesPerColumn = 0;
        int maxCodePoints = 0;
        int nonTextSampleValues = 0;
        int blankSampleValues = 0;
        int controlCharacterSampleValues = 0;
        int unsortedOrDuplicateColumns = 0;

        for (Mschema.TableDef table : schema.tables().values()) {
            for (Mschema.FieldDef field : table.fields().values()) {
                boolean textType = TEXT_TYPES.contains(
                        field.type().toUpperCase(Locale.ROOT));
                if (textType) {
                    eligibleColumns++;
                }
                List<String> values = field.examples();
                if (values.isEmpty()) {
                    continue;
                }
                sampledColumns++;
                totalValues += values.size();
                maxValuesPerColumn = Math.max(maxValuesPerColumn, values.size());
                if (!textType) {
                    nonTextSampleValues += values.size();
                }
                if (!values.equals(values.stream().distinct().sorted().toList())) {
                    unsortedOrDuplicateColumns++;
                }
                for (String value : values) {
                    maxCodePoints = Math.max(
                            maxCodePoints, value.codePointCount(0, value.length()));
                    if (value.isBlank()) {
                        blankSampleValues++;
                    }
                    if (containsForbiddenCharacter(value)) {
                        controlCharacterSampleValues++;
                    }
                }
            }
        }
        return new SampleAudit(
                eligibleColumns,
                sampledColumns,
                totalValues,
                maxValuesPerColumn,
                maxCodePoints,
                nonTextSampleValues,
                blankSampleValues,
                controlCharacterSampleValues,
                unsortedOrDuplicateColumns);
    }

    private static List<String> directSamples(
            Connection connection,
            String dbId,
            ColumnRef column,
            EvaluationSamplePolicy policy) throws SQLException {
        String quotedColumn = quoteIdentifier(column.column());
        String sql = "SELECT DISTINCT " + quotedColumn
                + " FROM " + quoteIdentifier(dbId) + "." + quoteIdentifier(column.table())
                + " WHERE " + quotedColumn + " IS NOT NULL"
                + " ORDER BY " + quotedColumn
                + " LIMIT " + policy.maxValuesPerColumn();

        try (Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(policy.queryTimeoutSeconds());
            statement.setMaxRows(policy.maxValuesPerColumn());
            try (ResultSet resultSet = statement.executeQuery(sql)) {
                Set<String> unique = new LinkedHashSet<>();
                while (resultSet.next() && unique.size() < policy.maxValuesPerColumn()) {
                    String value = sanitize(resultSet.getString(1), policy);
                    if (value != null) {
                        unique.add(value);
                    }
                }
                List<String> values = new ArrayList<>(unique);
                values.sort(String::compareTo);
                return List.copyOf(values);
            }
        }
    }

    private static String sanitize(String raw, EvaluationSamplePolicy policy) {
        if (raw == null) {
            return null;
        }
        String value = raw.strip();
        if (value.isEmpty()
                || value.codePointCount(0, value.length()) > policy.maxValueCodePoints()
                || containsForbiddenCharacter(value)) {
            return null;
        }
        return value;
    }

    private static boolean containsForbiddenCharacter(String value) {
        return value.codePoints().anyMatch(codePoint -> {
            int type = Character.getType(codePoint);
            return Character.isISOControl(codePoint)
                    || type == Character.FORMAT
                    || type == Character.LINE_SEPARATOR
                    || type == Character.PARAGRAPH_SEPARATOR;
        });
    }

    private static String quoteIdentifier(String value) {
        if (value == null || value.isBlank() || value.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("数据库标识符不合法");
        }
        return "`" + value.replace("`", "``") + "`";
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

    private record ColumnRef(String table, String column) {
    }

    private record SampleAudit(
            int eligibleColumns,
            int sampledColumns,
            int totalValues,
            int maxValuesPerColumn,
            int maxCodePoints,
            int nonTextSampleValues,
            int blankSampleValues,
            int controlCharacterSampleValues,
            int unsortedOrDuplicateColumns) {
    }
}
