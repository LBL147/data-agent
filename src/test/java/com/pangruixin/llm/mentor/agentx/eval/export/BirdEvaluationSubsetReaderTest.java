package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BirdEvaluationSubsetReaderTest {

    private static final Path FROZEN_SUBSET =
            Path.of("eval", "datasets", "bird", "subset-20.jsonl");
    private static final long FROZEN_SIZE = 13_979L;
    private static final String FROZEN_SHA256 =
            "D696A8A5ACA1502C9C3B99254800AC6812EA7D9A92C2219A231772D50C810A12";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final BirdEvaluationSubsetReader reader =
            new BirdEvaluationSubsetReader();

    @Test
    void loadsFrozenSubsetAndExposesOnlySafeRoutingFields() {
        BirdEvaluationSubsetReader.LockedSubset subset =
                reader.load(FROZEN_SUBSET, FROZEN_SIZE, FROZEN_SHA256);

        assertEquals("eval/datasets/bird/subset-20.jsonl", subset.sourcePath());
        assertEquals(FROZEN_SIZE, subset.sizeBytes());
        assertEquals(FROZEN_SHA256.toLowerCase(), subset.sha256());
        assertEquals(20, subset.rowCount());
        assertEquals(10, subset.countsByDb().get("formula_1"));
        assertEquals(10, subset.countsByDb().get("student_club"));
        assertEquals(20, subset.rowsByQuestionId().size());
        assertEquals(
                "bird-mini-dev/formula_1",
                subset.rowsByQuestionId().get(292).targetId());
        assertEquals(
                "student_club",
                subset.rowsByQuestionId().get(297).dbId());
        assertEquals(
                "simple",
                subset.rowsByQuestionId().get(297).difficulty());
        assertEquals(
                List.of(
                        "questionId",
                        "dbId",
                        "targetId",
                        "difficulty",
                        "evidencePresent"),
                java.util.Arrays.stream(
                                BirdEvaluationArtifactExporter.SubsetTargetRow.class
                                        .getRecordComponents())
                        .map(component -> component.getName())
                        .toList());
    }

    @Test
    void rejectsWrongSizeAndWrongHashBeforeParsing() {
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.load(FROZEN_SUBSET, FROZEN_SIZE + 1, FROZEN_SHA256));
        assertThrows(
                IllegalArgumentException.class,
                () -> reader.load(
                        FROZEN_SUBSET,
                        FROZEN_SIZE,
                        "0000000000000000000000000000000000000000000000000000000000000000"));
    }

    @Test
    void rejectsDuplicateQuestionIdAndWrongTargetMapping(
            @TempDir Path tempDir) throws Exception {
        List<Map<String, Object>> rows = safeRows();
        rows.get(19).put("question_id", rows.get(0).get("question_id"));
        Path duplicate = writeSubset(tempDir, "duplicate.jsonl", rows);
        assertThrows(
                IllegalArgumentException.class,
                () -> load(duplicate));

        List<Map<String, Object>> wrongTargetRows = safeRows();
        wrongTargetRows.get(19).put(
                "target_id",
                "bird-mini-dev/formula_1");
        Path wrongTarget = writeSubset(
                tempDir, "wrong-target.jsonl", wrongTargetRows);
        assertThrows(
                IllegalArgumentException.class,
                () -> load(wrongTarget));
    }

    @Test
    void rejectsForbiddenSqlFieldAndThirdDatabase(
            @TempDir Path tempDir) throws Exception {
        List<Map<String, Object>> sqlRows = safeRows();
        sqlRows.get(0).put("SQL", "SELECT 1");
        Path sqlFile = writeSubset(tempDir, "gold.sql.jsonl", sqlRows);
        assertThrows(
                IllegalArgumentException.class,
                () -> load(sqlFile));

        List<Map<String, Object>> thirdDbRows = safeRows();
        thirdDbRows.get(0).put("db_id", "third_db");
        thirdDbRows.get(0).put("target_id", "bird-mini-dev/third_db");
        Path thirdDbFile = writeSubset(tempDir, "third-db.jsonl", thirdDbRows);
        assertThrows(
                IllegalArgumentException.class,
                () -> load(thirdDbFile));
    }

    private BirdEvaluationSubsetReader.LockedSubset load(Path path)
            throws Exception {
        return reader.load(
                path,
                Files.size(path),
                sha256(Files.readAllBytes(path)));
    }

    private static Path writeSubset(
            Path directory,
            String fileName,
            List<Map<String, Object>> rows) throws Exception {
        Path path = directory.resolve(fileName);
        StringBuilder jsonl = new StringBuilder();
        for (Map<String, Object> row : rows) {
            jsonl.append(JSON.writeValueAsString(row)).append('\n');
        }
        Files.writeString(path, jsonl, StandardCharsets.UTF_8);
        return path;
    }

    private static List<Map<String, Object>> safeRows() {
        List<Map<String, Object>> rows = new ArrayList<>();
        for (int index = 0; index < 10; index++) {
            rows.add(row(
                    100 + index,
                    "formula_1",
                    "bird-mini-dev/formula_1",
                    "challenging",
                    true));
        }
        for (int index = 0; index < 10; index++) {
            rows.add(row(
                    200 + index,
                    "student_club",
                    "bird-mini-dev/student_club",
                    "moderate",
                    index % 2 == 0));
        }
        return rows;
    }

    private static Map<String, Object> row(
            int questionId,
            String dbId,
            String targetId,
            String difficulty,
            boolean evidencePresent) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("question_id", questionId);
        row.put("db_id", dbId);
        row.put("target_id", targetId);
        row.put("difficulty", difficulty);
        row.put("evidence_present", evidencePresent);
        row.put("question", "human-readable question text is not exported");
        row.put("evidence", "human-readable evidence text is not exported");
        return row;
    }

    private static String sha256(byte[] bytes) throws Exception {
        return java.util.HexFormat.of().formatHex(
                MessageDigest.getInstance("SHA-256").digest(bytes))
                .toUpperCase(java.util.Locale.ROOT);
    }
}
