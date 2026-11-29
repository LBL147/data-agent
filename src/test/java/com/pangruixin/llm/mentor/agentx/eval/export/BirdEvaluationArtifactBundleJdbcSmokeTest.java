package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.eval.agent.BirdEvaluationToolset;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.export.BirdEvaluationArtifactBundleExporter.TargetExpectation;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescription;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescriptionCatalog;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSamplePolicy;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSampleCollector;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaService;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetResolver;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.MschemaIntrospector;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.pangruixin.llm.mentor.agentx.service.SensitiveFilter;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Environment-gated real export runner.
 *
 * <p>Without BIRD_EVAL_* environment variables this test skips. When all
 * variables are present it must fail on any schema mismatch; it must not turn
 * a partial or mismatched real export into a skip.</p>
 */
class BirdEvaluationArtifactBundleJdbcSmokeTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");
    private static final Path SCHEMA_PATH =
            Path.of("eval", "datasets", "bird", "schema", "mysql.json");
    private static final long SCHEMA_SIZE = 76_862L;
    private static final String SCHEMA_SHA256 =
            "5b02cc1dcef5d505687ed5e02964fe6c7708aa755e9abc70a17a1243f858e0ce";
    private static final Path SUBSET_PATH =
            Path.of("eval", "datasets", "bird", "subset-20.jsonl");
    private static final long SUBSET_SIZE = 13_979L;
    private static final String SUBSET_SHA256 =
            "d696a8a5aca1502c9c3b99254800ac6812ea7d9a92c2219a231772d50c810a12";
    private static final String POLICY =
            EvaluationSchemaSnapshot
                    .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1;
    private static final ObjectMapper JSON = new ObjectMapper();

    private static final String USER = System.getenv("BIRD_EVAL_DB_USER");
    private static final String FORMULA_URL =
            System.getenv("BIRD_EVAL_FORMULA1_JDBC_URL");
    private static final String FORMULA_PASSWORD_FILE =
            System.getenv("BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE");
    private static final String STUDENT_URL =
            System.getenv("BIRD_EVAL_STUDENT_CLUB_JDBC_URL");
    private static final String STUDENT_PASSWORD_FILE =
            System.getenv("BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE");
    private static final String EXPORT_DIRECTORY =
            System.getenv("BIRD_EVAL_EXPORT_DIR");

    @Test
    void exportsVerifiedDualTargetBundleWithoutCredentialsInArtifacts()
            throws Exception {
        assumeConfigured();

        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        EvaluationTargetRegistry registry =
                EvaluationTargetRegistry.fromDualEnvironment();
        EvaluationTargetResolver resolver = new EvaluationTargetResolver(registry);
        EvaluationExecutionContext formulaContext =
                resolver.resolveFromTrustedTargetId(
                        EvaluationTargetRegistry.FORMULA_1_TARGET_ID);
        EvaluationExecutionContext studentContext =
                resolver.resolveFromTrustedTargetId(
                        EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID);
        BirdSchemaDescriptionCatalog catalog =
                BirdSchemaDescriptionCatalog.fromLockedFile(
                        SCHEMA_PATH, SCHEMA_SIZE, SCHEMA_SHA256);
        BirdSchemaDescription formulaOfficial = catalog.select("formula_1");
        BirdSchemaDescription studentOfficial = catalog.select("student_club");
        BirdEvaluationSubsetReader.LockedSubset subset =
                new BirdEvaluationSubsetReader().load(
                        SUBSET_PATH, SUBSET_SIZE, SUBSET_SHA256);

        try (EvaluationDataSourceManager manager =
                     new EvaluationDataSourceManager(registry)) {
            EvaluationSchemaService schemaService = new EvaluationSchemaService(
                    manager,
                    new MschemaIntrospector(
                            refusingMainDataSource(),
                            new SensitiveFilter(false, List.of())));

            EvaluationSchemaSnapshot formulaSnapshot =
                    schemaService.snapshotForArtifactExport(
                            formulaContext,
                            catalog,
                            EvaluationSamplePolicy.DEFAULT,
                            new EvaluationSchemaSampleCollector());
            EvaluationSchemaSnapshot studentSnapshot =
                    schemaService.snapshotForArtifactExport(
                            studentContext,
                            catalog,
                            EvaluationSamplePolicy.DEFAULT,
                            new EvaluationSchemaSampleCollector());

            assertRuntime(manager, formulaContext, "formula_1");
            assertRuntime(manager, studentContext, "student_club");

            List<EvaluationSchemaSnapshot> snapshots =
                    List.of(formulaSnapshot, studentSnapshot);
            List<TargetExpectation> expectations = List.of(
                    expectation(formulaContext.target(), formulaOfficial),
                    expectation(studentContext.target(), studentOfficial));
            BirdEvaluationArtifactBundlePrecheck.PrecheckResult precheck =
                    new BirdEvaluationArtifactBundlePrecheck().check(
                            snapshots, catalog, subset, expectations);
            assertTrue(
                    precheck.ok(),
                    () -> "真实 Schema 预检查失败：" + precheck.mismatches());

            List<ToolCallback> callbacks = toolCallbacks(
                    config, formulaSnapshot, manager);
            Path output = Path.of(EXPORT_DIRECTORY).toAbsolutePath().normalize();
            BirdEvaluationArtifactBundleExporter.BundleResult bundle =
                    new BirdEvaluationArtifactBundleExporter().export(
                            snapshots,
                            callbacks,
                            subset,
                            expectations,
                            output);

            assertEquals(5, bundle.artifacts().size());
            assertEquals(
                    Set.of(
                            "formula_1.snapshot.json",
                            "student_club.snapshot.json",
                            "bird-four-tools.schema.json",
                            "subset-20.target-map.json",
                            "precheck.json"),
                    bundle.artifacts().stream()
                            .map(BirdEvaluationArtifactBundleExporter
                                    .WrittenArtifact::fileName)
                            .collect(java.util.stream.Collectors.toSet()));
            assertEquals(
                    bundle.artifacts().stream()
                            .filter(artifact -> artifact.role().equals("precheck"))
                            .findFirst()
                            .orElseThrow()
                            .sha256(),
                    bundle.precheckSha256());

            JsonNode precheckArtifact = JSON.readTree(
                    output.resolve(
                            BirdEvaluationArtifactBundleExporter.PRECHECK_FILE_NAME)
                            .toFile());
            assertTrue(precheckArtifact.path("ok").asBoolean());
            assertEquals(20, precheckArtifact.path("subset_row_count").asInt());
            assertEquals(10, precheckArtifact.path("subset_counts_by_db")
                    .path("formula_1").asInt());
            assertEquals(10, precheckArtifact.path("subset_counts_by_db")
                    .path("student_club").asInt());
            assertEquals(4, precheckArtifact.path("tool_schema")
                    .path("tool_count").asInt());
            for (java.util.Iterator<java.util.Map.Entry<String, JsonNode>> it =
                 precheckArtifact.path("checks").fields(); it.hasNext(); ) {
                java.util.Map.Entry<String, JsonNode> check = it.next();
                assertEquals("PASS", check.getValue().asText(), check.getKey());
            }
            assertEquals(SUBSET_SHA256, precheckArtifact.path("subset_sha256").asText());

            String bundleText = String.join(
                    "\n",
                    Files.readString(output.resolve("formula_1.snapshot.json")),
                    Files.readString(output.resolve("student_club.snapshot.json")),
                    Files.readString(output.resolve("bird-four-tools.schema.json")),
                    Files.readString(output.resolve("subset-20.target-map.json")),
                    Files.readString(output.resolve("precheck.json")));
            for (String marker : List.of(
                    "jdbc:mysql", "bird_ro", "127.0.0.1", "13307", "13308",
                    "password", "BIRD_EVAL_")) {
                assertFalse(bundleText.contains(marker), marker);
            }
            String targetMap = Files.readString(
                    output.resolve("subset-20.target-map.json"));
            assertFalse(targetMap.contains("\"question\":"));
            assertFalse(targetMap.contains("\"evidence\":"));
            assertFalse(targetMap.contains("\"gold"));

            System.out.printf(
                    "[step-8.6b2] precheck=PASS tables=%d+%d "
                            + "columns=%d+%d foreignKeys=%d+%d "
                            + "described=%d+%d output=%s%n",
                    precheck.targets().get(0).tableCount(),
                    precheck.targets().get(1).tableCount(),
                    precheck.targets().get(0).columnCount(),
                    precheck.targets().get(1).columnCount(),
                    precheck.targets().get(0).foreignKeyCount(),
                    precheck.targets().get(1).foreignKeyCount(),
                    precheck.targets().get(0).describedFieldCount(),
                    precheck.targets().get(1).describedFieldCount(),
                    output);
        }
    }

    private static void assertRuntime(
            EvaluationDataSourceManager manager,
            EvaluationExecutionContext context,
            String expectedDatabase) throws SQLException {
        try (Connection connection = manager.acquire(context).getConnection()) {
            assertTrue(connection.isReadOnly());
            assertEquals(expectedDatabase, scalarString(
                    connection, "SELECT DATABASE()"));
            assertEquals("8.4.0", scalarString(
                    connection, "SELECT VERSION()"));
            assertTrue(scalarString(connection, "SELECT CURRENT_USER()")
                    .startsWith("bird_ro@"));
            List<String> databases = strings(connection, "SHOW DATABASES");
            assertTrue(databases.contains(expectedDatabase));
            assertFalse(databases.contains("dodo_agentx"));
        }
    }

    private static List<ToolCallback> toolCallbacks(
            BenchmarkBirdConfig config,
            EvaluationSchemaSnapshot snapshot,
            EvaluationDataSourceManager manager) {
        return List.copyOf(Arrays.asList(
                BirdEvaluationToolset.create(
                        config,
                        snapshot,
                        manager,
                        mock(ExplainPrecheckService.class),
                        mock(ReadOnlyQueryRunner.class)).toolCallbacks()));
    }

    private static TargetExpectation expectation(
            EvaluationTarget target,
            BirdSchemaDescription official) {
        int columns = official.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum();
        int foreignKeys = official.tables().values().stream()
                .mapToInt(table -> table.foreignKeys().size())
                .sum();
        int described = (int) official.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.description().isBlank())
                .count();
        return new TargetExpectation(
                target.targetId(),
                target.dbId(),
                POLICY,
                official.tables().size(),
                columns,
                foreignKeys,
                described);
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

    private static String scalarString(Connection connection, String sql)
            throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            if (!resultSet.next()) {
                throw new SQLException("查询没有返回结果");
            }
            return resultSet.getString(1);
        }
    }

    private static List<String> strings(Connection connection, String sql)
            throws SQLException {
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
        assumeTrue(hasText(USER) && "bird_ro".equals(USER.trim()),
                "缺少只读账号 BIRD_EVAL_DB_USER=bird_ro");
        assumeTrue(hasText(FORMULA_URL),
                "缺少 BIRD_EVAL_FORMULA1_JDBC_URL");
        assumeTrue(hasText(STUDENT_URL),
                "缺少 BIRD_EVAL_STUDENT_CLUB_JDBC_URL");
        assumeTrue(hasText(FORMULA_PASSWORD_FILE)
                        && Files.isReadable(Path.of(FORMULA_PASSWORD_FILE)),
                "BIRD_EVAL_FORMULA1_DB_PASSWORD_FILE 不可读");
        assumeTrue(hasText(STUDENT_PASSWORD_FILE)
                        && Files.isReadable(Path.of(STUDENT_PASSWORD_FILE)),
                "BIRD_EVAL_STUDENT_CLUB_DB_PASSWORD_FILE 不可读");
        assumeTrue(hasText(EXPORT_DIRECTORY),
                "缺少 BIRD_EVAL_EXPORT_DIR");
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
