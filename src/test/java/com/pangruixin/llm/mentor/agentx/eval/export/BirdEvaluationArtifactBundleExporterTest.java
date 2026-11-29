package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.agent.BirdEvaluationToolset;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfig;
import com.pangruixin.llm.mentor.agentx.eval.config.BenchmarkBirdConfigLoader;
import com.pangruixin.llm.mentor.agentx.eval.export.BirdEvaluationArtifactBundleExporter.TargetExpectation;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationDataSourceManager;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTarget;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTestFixtures;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.tool.ToolCallback;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class BirdEvaluationArtifactBundleExporterTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");
    private static final Path FROZEN_SUBSET =
            Path.of("eval", "datasets", "bird", "subset-20.jsonl");
    private static final long FROZEN_SIZE = 13_979L;
    private static final String FROZEN_SHA256 =
            "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12";
    private static final String SNAPSHOT_POLICY =
            EvaluationSchemaSnapshot
                    .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1;
    private static final ObjectMapper JSON = new ObjectMapper();

    private final BirdEvaluationArtifactBundleExporter exporter =
            new BirdEvaluationArtifactBundleExporter();

    @Test
    void exportsCompleteDeterministicBundleWithoutOpeningDatabase(
            @TempDir Path tempDir) throws Exception {
        EvaluationTarget formulaTarget =
                EvaluationTestFixtures.formula1Target();
        EvaluationTarget studentTarget =
                EvaluationTestFixtures.studentClubTarget();
        List<EvaluationSchemaSnapshot> snapshots = List.of(
                snapshot(formulaTarget, false),
                snapshot(studentTarget, false));
        List<TargetExpectation> expectations = List.of(
                expectation(formulaTarget, 13, 13, 1, 13),
                expectation(studentTarget, 8, 8, 1, 8));
        BirdEvaluationSubsetReader.LockedSubset subset = frozenSubset();
        AtomicInteger opens = new AtomicInteger();
        List<ToolCallback> callbacks = callbacks(formulaTarget, opens);

        Path firstDirectory = tempDir.resolve("first");
        BirdEvaluationArtifactBundleExporter.BundleResult first =
                exporter.export(
                        snapshots,
                        callbacks,
                        subset,
                        expectations,
                        firstDirectory);

        assertEquals(5, first.artifacts().size());
        assertEquals(0, opens.get());
        assertEquals(
                Set.of(
                        "formula_1.snapshot.json",
                        "student_club.snapshot.json",
                        "bird-four-tools.schema.json",
                        "subset-20.target-map.json",
                        "precheck.json"),
                first.artifacts().stream()
                        .map(BirdEvaluationArtifactBundleExporter.WrittenArtifact::fileName)
                        .collect(java.util.stream.Collectors.toSet()));
        assertEquals(
                first.artifacts().stream()
                        .filter(artifact -> artifact.role().equals("precheck"))
                        .findFirst()
                        .orElseThrow()
                        .sha256(),
                first.precheckSha256());

        Path precheckPath = firstDirectory.resolve(
                BirdEvaluationArtifactBundleExporter.PRECHECK_FILE_NAME);
        JsonNode precheck = JSON.readTree(precheckPath.toFile());
        assertTrue(precheck.path("ok").asBoolean());
        assertEquals(20, precheck.path("subset_row_count").asInt());
        assertEquals(10, precheck.path("subset_counts_by_db")
                .path("formula_1").asInt());
        assertEquals(10, precheck.path("subset_counts_by_db")
                .path("student_club").asInt());
        assertEquals(2, precheck.path("targets").size());
        assertEquals("formula_1", precheck.path("targets").get(0)
                .path("db_id").asText());
        assertEquals("student_club", precheck.path("targets").get(1)
                .path("db_id").asText());
        assertEquals(4, precheck.path("tool_schema")
                .path("tool_count").asInt());
        assertEquals(20, precheck.path("target_map")
                .path("row_count").asInt());
        for (java.util.Iterator<Map.Entry<String, JsonNode>> it =
                     precheck.path("checks").fields(); it.hasNext();) {
            Map.Entry<String, JsonNode> check = it.next();
            assertEquals("PASS", check.getValue().asText(), check.getKey());
        }

        String serializedBundle = String.join(
                "\n",
                Files.readString(firstDirectory.resolve(
                        "formula_1.snapshot.json")),
                Files.readString(firstDirectory.resolve(
                        "student_club.snapshot.json")),
                Files.readString(firstDirectory.resolve(
                        "bird-four-tools.schema.json")),
                Files.readString(firstDirectory.resolve(
                        "subset-20.target-map.json")),
                Files.readString(precheckPath));
        assertFalse(serializedBundle.contains("jdbc:mysql"));
        assertFalse(serializedBundle.contains("bird_ro"));
        assertFalse(serializedBundle.contains("13307"));
        assertFalse(serializedBundle.contains("13308"));
        String targetMapJson = Files.readString(
                firstDirectory.resolve("subset-20.target-map.json"));
        assertFalse(targetMapJson.contains("\"question\":"));
        assertFalse(targetMapJson.contains("\"evidence\":"));

        Path secondDirectory = tempDir.resolve("second");
        BirdEvaluationArtifactBundleExporter.BundleResult second =
                exporter.export(
                        snapshots,
                        callbacks,
                        subset,
                        expectations,
                        secondDirectory);
        assertEquals(first.artifacts(), second.artifacts());
        assertEquals(first.precheckSizeBytes(), second.precheckSizeBytes());
        assertEquals(first.precheckSha256(), second.precheckSha256());
        assertEquals(
                sha256(Files.readAllBytes(precheckPath)),
                first.precheckSha256());
    }

    @Test
    void rejectsExpectationMismatchBeforeCreatingOutput(
            @TempDir Path tempDir) throws Exception {
        EvaluationTarget formulaTarget =
                EvaluationTestFixtures.formula1Target();
        EvaluationTarget studentTarget =
                EvaluationTestFixtures.studentClubTarget();
        List<EvaluationSchemaSnapshot> snapshots = List.of(
                snapshot(formulaTarget, false),
                snapshot(studentTarget, false));
        List<TargetExpectation> expectations = List.of(
                expectation(formulaTarget, 12, 13, 1, 13),
                expectation(studentTarget, 8, 8, 1, 8));
        Path output = tempDir.resolve("must-not-exist");

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.export(
                        snapshots,
                        callbacks(formulaTarget, new AtomicInteger()),
                        frozenSubset(),
                        expectations,
                        output));
        assertFalse(Files.exists(output));
    }

    @Test
    void rejectsSubsetThatDoesNotMatchSnapshotTargets(
            @TempDir Path tempDir) throws Exception {
        EvaluationTarget formulaTarget =
                EvaluationTestFixtures.formula1Target();
        EvaluationTarget thirdTarget =
                EvaluationTestFixtures.syntheticTarget("third_db");
        List<EvaluationSchemaSnapshot> snapshots = List.of(
                snapshot(formulaTarget, false),
                snapshot(thirdTarget, false));
        List<TargetExpectation> expectations = List.of(
                expectation(formulaTarget, 13, 13, 1, 13),
                expectation(thirdTarget, 1, 1, 0, 1));
        Path output = tempDir.resolve("must-not-exist");

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.export(
                        snapshots,
                        callbacks(formulaTarget, new AtomicInteger()),
                        frozenSubset(),
                        expectations,
                        output));
        assertFalse(Files.exists(output));
    }

    @Test
    void refusesToOverwriteAnExistingArtifact(@TempDir Path tempDir)
            throws Exception {
        EvaluationTarget formulaTarget =
                EvaluationTestFixtures.formula1Target();
        EvaluationTarget studentTarget =
                EvaluationTestFixtures.studentClubTarget();
        Path output = tempDir.resolve("existing");
        Files.createDirectories(output);
        Path sentinel = output.resolve("bird-four-tools.schema.json");
        Files.writeString(
                sentinel,
                "sentinel",
                StandardCharsets.UTF_8);

        assertThrows(
                IllegalStateException.class,
                () -> exporter.export(
                        List.of(
                                snapshot(formulaTarget, false),
                                snapshot(studentTarget, false)),
                        callbacks(formulaTarget, new AtomicInteger()),
                        frozenSubset(),
                        List.of(
                                expectation(formulaTarget, 13, 13, 1, 13),
                                expectation(studentTarget, 8, 8, 1, 8)),
                        output));
        assertEquals("sentinel", Files.readString(sentinel));
    }

    private static BirdEvaluationSubsetReader.LockedSubset frozenSubset() {
        return new BirdEvaluationSubsetReader().load(
                FROZEN_SUBSET, FROZEN_SIZE, FROZEN_SHA256);
    }

    private static TargetExpectation expectation(
            EvaluationTarget target,
            int tableCount,
            int columnCount,
            int foreignKeyCount,
            int describedFieldCount) {
        return new TargetExpectation(
                target.targetId(),
                target.dbId(),
                SNAPSHOT_POLICY,
                tableCount,
                columnCount,
                foreignKeyCount,
                describedFieldCount);
    }

    private static List<ToolCallback> callbacks(
            EvaluationTarget target,
            AtomicInteger opens) {
        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(target),
                ignored -> {
                    opens.incrementAndGet();
                    return dataSource;
                });
        return List.of(BirdEvaluationToolset.create(
                config,
                snapshot(target, false),
                manager,
                mock(ExplainPrecheckService.class),
                mock(ReadOnlyQueryRunner.class)).toolCallbacks());
    }

    private static EvaluationSchemaSnapshot snapshot(
            EvaluationTarget target,
            boolean reverse) {
        List<String> sortedTables = new ArrayList<>(
                target.schema().canonicalTableNames());
        sortedTables.sort(Comparator.naturalOrder());
        List<String> tableNames = new ArrayList<>(sortedTables);
        if (reverse) {
            Collections.reverse(tableNames);
        }

        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        for (String tableName : tableNames) {
            Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
            fields.put("id", new Mschema.FieldDef(
                    "INT",
                    true,
                    false,
                    "synthetic " + tableName,
                    List.of("sample")));
            tables.put(tableName, new Mschema.TableDef(
                    "synthetic " + tableName,
                    fields));
        }
        List<Mschema.FkDef> foreignKeys = new ArrayList<>();
        if (sortedTables.size() >= 2) {
            foreignKeys.add(new Mschema.FkDef(
                    sortedTables.get(0),
                    "id",
                    sortedTables.get(1),
                    "id"));
        }
        Mschema schema = new Mschema(target.dbId(), tables, foreignKeys);
        return EvaluationSchemaSnapshot.of(
                EvaluationExecutionContext.of(target),
                schema,
                SNAPSHOT_POLICY);
    }

    private static String sha256(byte[] bytes) throws Exception {
        return java.util.HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(bytes))
                .toLowerCase(java.util.Locale.ROOT);
    }
}
