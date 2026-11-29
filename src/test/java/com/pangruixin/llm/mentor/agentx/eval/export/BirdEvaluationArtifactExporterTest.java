package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.agent.BirdEvaluationToolset;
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
import org.junit.jupiter.api.io.TempDir;
import org.springframework.ai.tool.ToolCallback;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class BirdEvaluationArtifactExporterTest {

    private static final Path CONFIG_PATH =
            Path.of("eval", "config", "benchmark-bird.yaml");
    private static final String SUBSET_SHA256 =
            "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final BirdEvaluationArtifactExporter exporter =
            new BirdEvaluationArtifactExporter();

    @Test
    void schemaArtifactIsDeterministicAndExcludesConnectionDetails() throws Exception {
        EvaluationTarget target = EvaluationTestFixtures.formula1Target();
        EvaluationSchemaSnapshot forward = snapshot(target, false);
        EvaluationSchemaSnapshot reverse = snapshot(target, true);

        BirdEvaluationArtifactExporter.ExportedArtifact first =
                exporter.exportSchemaSnapshot(
                        forward, target.schema().engineVersion());
        BirdEvaluationArtifactExporter.ExportedArtifact second =
                exporter.exportSchemaSnapshot(
                        reverse, target.schema().engineVersion());

        assertEquals("formula_1.snapshot.json", first.fileName());
        assertArrayEquals(first.bytes(), second.bytes());
        assertEquals(first.sha256(), second.sha256());
        assertEquals(64, first.sha256().length());
        assertEquals(first.sizeBytes(), first.bytes().length);

        String json = new String(first.bytes(), StandardCharsets.UTF_8);
        assertTrue(json.endsWith("\n"));
        assertFalse(json.contains("\r"));
        assertFalse(json.contains("jdbc:mysql"));
        assertFalse(json.contains("unused-password"));
        assertFalse(json.contains("bird_ro"));
        assertFalse(json.contains("13307"));
        assertFalse(json.contains("password_file"));

        JsonNode root = JSON.readTree(first.bytes());
        assertEquals(
                BirdEvaluationArtifactExporter.SCHEMA_ARTIFACT_VERSION,
                root.get("artifact_schema_version").asText());
        assertEquals(target.targetId(), root.get("target_id").asText());
        assertEquals("formula_1", root.get("db_id").asText());
        assertEquals(13, root.get("table_count").asInt());
        assertEquals(13, root.get("column_count").asInt());
        assertEquals(1, root.get("foreign_key_count").asInt());
        assertEquals(forward.schemaHash(), root.get("schema_hash").asText());
        assertTrue(root.get("schema").get("tables").has("circuits"));
        assertFalse(root.get("schema").get("tables").has("member"));

        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exportSchemaSnapshot(forward, " "));
    }

    @Test
    void toolSchemaComesFromTheRealFourToolSurfaceAndIsDeterministic()
            throws Exception {
        AtomicInteger opens = new AtomicInteger();
        BirdEvaluationToolset toolset = toolset(opens);
        ToolCallback[] callbacks = toolset.toolCallbacks();
        ToolCallback[] reversed = Arrays.copyOf(callbacks, callbacks.length);
        Collections.reverse(Arrays.asList(reversed));

        BirdEvaluationArtifactExporter.ExportedArtifact first =
                exporter.exportToolSchema(Arrays.asList(callbacks));
        BirdEvaluationArtifactExporter.ExportedArtifact second =
                exporter.exportToolSchema(Arrays.asList(reversed));

        assertEquals("bird-four-tools.schema.json", first.fileName());
        assertArrayEquals(first.bytes(), second.bytes());
        assertEquals(0, opens.get());

        JsonNode root = JSON.readTree(first.bytes());
        assertEquals(
                BirdEvaluationArtifactExporter.TOOL_SCHEMA_ARTIFACT_VERSION,
                root.get("artifact_schema_version").asText());
        assertEquals(4, root.get("tool_count").asInt());

        Set<String> names = new LinkedHashSet<>();
        root.get("tools").forEach(tool ->
                names.add(tool.get("name").asText()));
        assertEquals(BirdEvaluationToolset.TOOL_NAMES, names);

        String json = new String(first.bytes(), StandardCharsets.UTF_8);
        assertFalse(json.contains("userId"));
        assertFalse(json.contains("targetId"));
        assertFalse(json.contains("dbId"));
        assertFalse(json.contains("jdbc:mysql"));
        assertFalse(json.contains("unused-password"));

        JsonNode executeSql = StreamSupport.stream(
                        root.get("tools").spliterator(), false)
                .filter(tool -> tool.get("name").asText().equals("executeSql"))
                .findFirst()
                .orElseThrow();
        assertTrue(executeSql.get("input_schema")
                .get("properties").has("sql"));
    }

    @Test
    void targetMapExportsOnlyTheTwentyAcceptedMappingsAndWritesExactBytes(
            @TempDir Path tempDir) throws Exception {
        List<BirdEvaluationArtifactExporter.SubsetTargetRow> rows =
                subsetRows();

        BirdEvaluationArtifactExporter.ExportedArtifact first =
                exporter.exportSubsetTargetMap(
                        "eval/datasets/bird/subset-20.jsonl",
                        13979,
                        SUBSET_SHA256,
                        rows);
        BirdEvaluationArtifactExporter.ExportedArtifact second =
                exporter.exportSubsetTargetMap(
                        "eval/datasets/bird/subset-20.jsonl",
                        13979,
                        SUBSET_SHA256,
                        List.copyOf(rows));

        assertArrayEquals(first.bytes(), second.bytes());
        JsonNode root = JSON.readTree(first.bytes());
        assertEquals(
                BirdEvaluationArtifactExporter.TARGET_MAP_ARTIFACT_VERSION,
                root.get("artifact_schema_version").asText());
        assertEquals(20, root.get("row_count").asInt());
        assertEquals(10, root.get("counts_by_db").get("formula_1").asInt());
        assertEquals(10, root.get("counts_by_db").get("student_club").asInt());
        assertEquals(20, root.get("rows").size());

        String json = new String(first.bytes(), StandardCharsets.UTF_8);
        assertFalse(json.contains("\"SQL\""));
        assertFalse(json.contains("\"question\""));
        assertFalse(json.contains("\"evidence\""));
        assertFalse(json.contains("jdbc:mysql"));

        JsonNode firstRow = root.get("rows").get(0);
        assertEquals(1, firstRow.get("ordinal").asInt());
        assertEquals(
                Set.of(
                        "ordinal",
                        "question_id",
                        "db_id",
                        "target_id",
                        "difficulty",
                        "evidence_present"),
                fieldNames(firstRow));

        Path written = exporter.write(first, tempDir.resolve(first.fileName()));
        assertTrue(Files.isRegularFile(written));
        assertArrayEquals(first.bytes(), Files.readAllBytes(written));

        List<BirdEvaluationArtifactExporter.SubsetTargetRow> tooShort =
                new ArrayList<>(rows.subList(0, 19));
        assertThrows(
                IllegalArgumentException.class,
                () -> exporter.exportSubsetTargetMap(
                        "eval/datasets/bird/subset-20.jsonl",
                        13979,
                        SUBSET_SHA256,
                        tooShort));
    }

    private static Set<String> fieldNames(JsonNode node) {
        return StreamSupport.stream(
                        ((Iterable<String>) () -> node.fieldNames()).spliterator(),
                        false)
                .collect(java.util.stream.Collectors.toSet());
    }

    private static BirdEvaluationToolset toolset(AtomicInteger opens) {
        BenchmarkBirdConfig config =
                new BenchmarkBirdConfigLoader().load(CONFIG_PATH);
        EvaluationTarget target = EvaluationTestFixtures.formula1Target();
        HikariDataSource dataSource = mock(HikariDataSource.class);
        EvaluationDataSourceManager manager = EvaluationTestFixtures.manager(
                EvaluationTestFixtures.registry(target),
                ignored -> {
                    opens.incrementAndGet();
                    return dataSource;
                });
        return BirdEvaluationToolset.create(
                config,
                snapshot(target, false),
                manager,
                mock(ExplainPrecheckService.class),
                mock(ReadOnlyQueryRunner.class));
    }

    private static EvaluationSchemaSnapshot snapshot(
            EvaluationTarget target,
            boolean reverse) {
        List<String> sortedTableNames = new ArrayList<>(
                target.schema().canonicalTableNames());
        sortedTableNames.sort(String::compareTo);
        List<String> tableNames = new ArrayList<>(sortedTableNames);
        if (reverse) {
            Collections.reverse(tableNames);
        }

        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        for (String tableName : tableNames) {
            Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
            fields.put("id", new Mschema.FieldDef(
                    "INT", true, false, "synthetic " + tableName, List.of()));
            tables.put(tableName, new Mschema.TableDef(
                    "synthetic " + tableName, fields));
        }
        List<Mschema.FkDef> foreignKeys = new ArrayList<>();
        if (sortedTableNames.size() >= 2) {
            foreignKeys.add(new Mschema.FkDef(
                    sortedTableNames.get(0),
                    "id",
                    sortedTableNames.get(1),
                    "id"));
        }
        Mschema schema = new Mschema(target.dbId(), tables, foreignKeys);
        return EvaluationSchemaSnapshot.of(
                EvaluationExecutionContext.of(target),
                schema,
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
    }

    private static List<BirdEvaluationArtifactExporter.SubsetTargetRow> subsetRows() {
        int[] formulaQuestions =
                {292, 282, 278, 277, 268, 294, 258, 241, 246, 242};
        int[] studentQuestions =
                {322, 330, 307, 327, 310, 314, 305, 296, 300, 297};
        List<BirdEvaluationArtifactExporter.SubsetTargetRow> rows =
                new ArrayList<>();
        for (int questionId : formulaQuestions) {
            rows.add(new BirdEvaluationArtifactExporter.SubsetTargetRow(
                    questionId,
                    "formula_1",
                    "bird-mini-dev/formula_1",
                    "challenging",
                    true));
        }
        for (int questionId : studentQuestions) {
            rows.add(new BirdEvaluationArtifactExporter.SubsetTargetRow(
                    questionId,
                    "student_club",
                    "bird-mini-dev/student_club",
                    "challenging",
                    true));
        }
        return rows;
    }
}
