package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Loads the frozen BIRD engineering subset and exposes only target-routing fields.
 *
 * <p>The source file may contain question text and evidence for human review.
 * Those values are deliberately not copied into {@link LockedSubset}, so the
 * export pipeline cannot accidentally serialize them into machine artifacts.</p>
 */
public final class BirdEvaluationSubsetReader {

    private static final int EXPECTED_ROWS = 20;
    private static final int EXPECTED_DB_COUNT = 2;
    private static final Set<String> DIFFICULTIES =
            Set.of("challenging", "moderate", "simple");
    private static final Set<String> FORBIDDEN_FIELDS = Set.of(
            "sql",
            "gold",
            "gold_sql",
            "answer",
            "reference_sql",
            "solution");
    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");

    private final ObjectMapper objectMapper;

    public BirdEvaluationSubsetReader() {
        this.objectMapper = new ObjectMapper();
    }

    public LockedSubset load(
            Path path,
            long expectedSizeBytes,
            String expectedSha256) {
        Objects.requireNonNull(path, "path 不能为空");
        if (expectedSizeBytes <= 0) {
            throw new IllegalArgumentException("expectedSizeBytes 必须大于 0");
        }
        String expectedHash = requireSha256(expectedSha256);

        byte[] bytes;
        try {
            bytes = Files.readAllBytes(path);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取 BIRD 子集：" + path, e);
        }
        if (bytes.length != expectedSizeBytes) {
            throw new IllegalArgumentException(
                    "BIRD 子集大小不一致：expected=" + expectedSizeBytes
                            + ", actual=" + bytes.length);
        }

        String actualHash = sha256Hex(bytes);
        if (!actualHash.equals(expectedHash)) {
            throw new IllegalArgumentException(
                    "BIRD 子集 SHA-256 不一致：expected=" + expectedHash
                            + ", actual=" + actualHash);
        }

        return new LockedSubset(
                displayPath(path),
                bytes.length,
                actualHash,
                parseRows(decodeUtf8(bytes)));
    }

    private List<BirdEvaluationArtifactExporter.SubsetTargetRow> parseRows(String jsonl) {
        List<String> lines = jsonl.lines().toList();
        if (lines.size() != EXPECTED_ROWS) {
            throw new IllegalArgumentException(
                    "BIRD 子集必须恰好 " + EXPECTED_ROWS + " 行，实际为 " + lines.size());
        }

        List<BirdEvaluationArtifactExporter.SubsetTargetRow> rows =
                new ArrayList<>(EXPECTED_ROWS);
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index);
            if (line.isBlank()) {
                throw new IllegalArgumentException(
                        "BIRD 子集第 " + (index + 1) + " 行为空白");
            }
            JsonNode node = parseObject(line, index);
            rejectForbiddenFields(node, index);
            rows.add(new BirdEvaluationArtifactExporter.SubsetTargetRow(
                    requireInteger(node, "question_id", index),
                    requireText(node, "db_id", index),
                    requireText(node, "target_id", index),
                    requireDifficulty(node, index),
                    requireBoolean(node, "evidence_present", index)));
        }
        return List.copyOf(rows);
    }

    private JsonNode parseObject(String line, int index) {
        try {
            JsonNode node = objectMapper.readTree(line);
            if (node == null || !node.isObject()) {
                throw new IllegalArgumentException(
                        "BIRD 子集第 " + (index + 1) + " 行必须是 JSON object");
            }
            return node;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "BIRD 子集第 " + (index + 1) + " 行不是有效 JSON", e);
        }
    }

    private static void rejectForbiddenFields(JsonNode node, int index) {
        node.fieldNames().forEachRemaining(field -> {
            if (FORBIDDEN_FIELDS.contains(field.toLowerCase(Locale.ROOT))) {
                throw new IllegalArgumentException(
                        "BIRD 子集第 " + (index + 1)
                                + " 行包含禁止字段：" + field);
            }
        });
    }

    private static int requireInteger(JsonNode node, String field, int index) {
        JsonNode value = node.get(field);
        if (value == null || !value.isIntegralNumber()
                || !value.canConvertToInt()) {
            throw new IllegalArgumentException(
                    "BIRD 子集第 " + (index + 1) + " 行 " + field + " 必须是整数");
        }
        return value.intValue();
    }

    private static String requireText(JsonNode node, String field, int index) {
        JsonNode value = node.get(field);
        if (value == null || !value.isTextual() || value.asText().isBlank()) {
            throw new IllegalArgumentException(
                    "BIRD 子集第 " + (index + 1) + " 行 " + field + " 必须是非空文本");
        }
        return value.asText().trim();
    }

    private static String requireDifficulty(JsonNode node, int index) {
        String difficulty = requireText(node, "difficulty", index);
        if (!DIFFICULTIES.contains(difficulty)) {
            throw new IllegalArgumentException(
                    "BIRD 子集第 " + (index + 1) + " 行 difficulty 非法：" + difficulty);
        }
        return difficulty;
    }

    private static boolean requireBoolean(JsonNode node, String field, int index) {
        JsonNode value = node.get(field);
        if (value == null || !value.isBoolean()) {
            throw new IllegalArgumentException(
                    "BIRD 子集第 " + (index + 1) + " 行 " + field + " 必须是布尔值");
        }
        return value.booleanValue();
    }

    private static String displayPath(Path path) {
        return path.normalize().toString().replace('\\', '/');
    }

    private static String decodeUtf8(byte[] bytes) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();
        } catch (CharacterCodingException e) {
            throw new IllegalArgumentException("BIRD 子集不是有效 UTF-8", e);
        }
    }

    private static String sha256Hex(byte[] bytes) {
        try {
            return java.util.HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }

    private static String requireSha256(String value) {
        String hash = requireText(value, "expectedSha256");
        hash = hash.toLowerCase(Locale.ROOT);
        if (!SHA_256.matcher(hash).matches()) {
            throw new IllegalArgumentException(
                    "expectedSha256 必须是 64 位十六进制 SHA-256");
        }
        return hash;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return trimmed;
    }

    /**
     * Immutable safe projection of the frozen subset.
     */
    public record LockedSubset(
            String sourcePath,
            long sizeBytes,
            String sha256,
            List<BirdEvaluationArtifactExporter.SubsetTargetRow> rows) {

        public LockedSubset {
            sourcePath = requireText(sourcePath, "sourcePath");
            if (sizeBytes <= 0) {
                throw new IllegalArgumentException("sizeBytes 必须大于 0");
            }
            sha256 = requireSha256(sha256);
            rows = List.copyOf(Objects.requireNonNull(rows, "rows 不能为空"));
            if (rows.size() != EXPECTED_ROWS) {
                throw new IllegalArgumentException(
                        "BIRD 子集必须恰好 " + EXPECTED_ROWS + " 行");
            }

            Set<Integer> questionIds = new HashSet<>();
            Map<String, Integer> countsByDb = new TreeMap<>();
            for (BirdEvaluationArtifactExporter.SubsetTargetRow row : rows) {
                Objects.requireNonNull(row, "子集行不能为空");
                if (!questionIds.add(row.questionId())) {
                    throw new IllegalArgumentException(
                            "BIRD 子集 question_id 重复：" + row.questionId());
                }
                if (!row.targetId().endsWith("/" + row.dbId())) {
                    throw new IllegalArgumentException(
                            "BIRD 子集 target_id 与 db_id 不匹配："
                                    + row.targetId() + " / " + row.dbId());
                }
                countsByDb.merge(row.dbId(), 1, Integer::sum);
            }
            if (countsByDb.size() != EXPECTED_DB_COUNT) {
                throw new IllegalArgumentException(
                        "BIRD 子集必须覆盖恰好 " + EXPECTED_DB_COUNT
                                + " 个 db_id，实际为 " + countsByDb.keySet());
            }
        }

        public int rowCount() {
            return rows.size();
        }

        public Map<String, Integer> countsByDb() {
            Map<String, Integer> counts = new TreeMap<>();
            for (BirdEvaluationArtifactExporter.SubsetTargetRow row : rows) {
                counts.merge(row.dbId(), 1, Integer::sum);
            }
            return Collections.unmodifiableMap(counts);
        }

        public Map<Integer, BirdEvaluationArtifactExporter.SubsetTargetRow>
                rowsByQuestionId() {
            Map<Integer, BirdEvaluationArtifactExporter.SubsetTargetRow> byId =
                    new TreeMap<>();
            for (BirdEvaluationArtifactExporter.SubsetTargetRow row : rows) {
                byId.put(row.questionId(), row);
            }
            return Collections.unmodifiableMap(byId);
        }

        private static String requireText(String value, String field) {
            Objects.requireNonNull(value, field + " 不能为空");
            String trimmed = value.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException(field + " 不能为空白");
            }
            return trimmed;
        }

        private static String requireSha256(String value) {
            String hash = requireText(value, "sha256").toLowerCase(Locale.ROOT);
            if (!SHA_256.matcher(hash).matches()) {
                throw new IllegalArgumentException(
                        "sha256 必须是 64 位十六进制 SHA-256");
            }
            return hash;
        }
    }
}
