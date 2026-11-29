package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import org.springframework.ai.tool.ToolCallback;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Writes a complete, deterministic BIRD artifact bundle for two accepted targets.
 *
 * <p>This class only consumes already-verified snapshots and the frozen
 * subset. It never opens a database, reads a password, reads annotations, or
 * serializes question/evidence/gold text. The environment-gated caller remains
 * responsible for obtaining the real snapshots and for database observations.</p>
 */
public final class BirdEvaluationArtifactBundleExporter {

    public static final String PRECHECK_ARTIFACT_VERSION =
            "bird-evaluation-artifact-bundle-precheck-v1";
    public static final String PRECHECK_FILE_NAME = "precheck.json";

    private static final int EXPECTED_TARGET_COUNT = 2;
    private static final int EXPECTED_TOOL_COUNT = 4;
    private static final Set<String> TARGET_MAP_FIELDS = Set.of(
            "ordinal",
            "question_id",
            "db_id",
            "target_id",
            "difficulty",
            "evidence_present");
    private static final List<String> CONNECTION_MARKERS = List.of(
            "jdbc:mysql",
            "jdbc:mariadb",
            "BIRD_EVAL_",
            "password_file",
            "passwordFile",
            "bird_ro",
            "127.0.0.1",
            "13307",
            "13308");
    private static final List<String> FORBIDDEN_MAP_MARKERS = List.of(
            "\"question\":",
            "\"SQL\":",
            "\"gold",
            "\"answer\"");
    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");

    private final BirdEvaluationArtifactExporter artifactExporter;
    private final ObjectMapper objectMapper;

    public BirdEvaluationArtifactBundleExporter() {
        this(new BirdEvaluationArtifactExporter());
    }

    BirdEvaluationArtifactBundleExporter(
            BirdEvaluationArtifactExporter artifactExporter) {
        this.artifactExporter = Objects.requireNonNull(
                artifactExporter, "artifactExporter 不能为空");
        this.objectMapper = new ObjectMapper();
    }

    public BundleResult export(
            List<EvaluationSchemaSnapshot> snapshots,
            List<? extends ToolCallback> toolCallbacks,
            BirdEvaluationSubsetReader.LockedSubset subset,
            List<TargetExpectation> expectations,
            Path outputDirectory) throws IOException {
        List<EvaluationSchemaSnapshot> ordered =
                validateSnapshotsAndExpectations(snapshots, expectations);
        BirdEvaluationSubsetReader.LockedSubset lockedSubset =
                Objects.requireNonNull(subset, "subset 不能为空");
        List<? extends ToolCallback> callbacks =
                Objects.requireNonNull(toolCallbacks, "toolCallbacks 不能为空");
        Objects.requireNonNull(outputDirectory, "outputDirectory 不能为空");

        Map<String, EvaluationSchemaSnapshot> snapshotsByDb = new TreeMap<>();
        for (EvaluationSchemaSnapshot snapshot : ordered) {
            snapshotsByDb.put(snapshot.context().dbId(), snapshot);
        }
        validateSubsetMatchesSnapshots(snapshotsByDb, lockedSubset);

        Map<String, TargetExpectation> expectationsByDb = new TreeMap<>();
        Set<String> expectationTargetIds = new HashSet<>();
        for (TargetExpectation expectation : expectations) {
            if (expectationsByDb.putIfAbsent(
                    expectation.dbId(), expectation) != null) {
                throw new IllegalArgumentException(
                        "目标预期 db_id 重复：" + expectation.dbId());
            }
            if (!expectationTargetIds.add(expectation.targetId())) {
                throw new IllegalArgumentException(
                        "目标预期 target_id 重复：" + expectation.targetId());
            }
        }
        if (!expectationsByDb.keySet().equals(snapshotsByDb.keySet())) {
            throw new IllegalArgumentException(
                    "目标预期 db_id 与 Schema 快照不一致：expectations="
                            + expectationsByDb.keySet() + ", snapshots="
                            + snapshotsByDb.keySet());
        }
        for (EvaluationSchemaSnapshot snapshot : ordered) {
            validateExpectedStructure(
                    snapshot, expectationsByDb.get(snapshot.context().dbId()));
        }
        if (ordered.get(0).schemaHash().equals(ordered.get(1).schemaHash())) {
            throw new IllegalArgumentException(
                    "两个目标的 Schema hash 不能相同");
        }

        Map<String, BirdEvaluationArtifactExporter.ExportedArtifact>
                schemaArtifacts = new LinkedHashMap<>();
        for (EvaluationSchemaSnapshot snapshot : ordered) {
            String engineVersion = snapshot.context().target().schema()
                    .engineVersion();
            BirdEvaluationArtifactExporter.ExportedArtifact first =
                    artifactExporter.exportSchemaSnapshot(snapshot, engineVersion);
            BirdEvaluationArtifactExporter.ExportedArtifact second =
                    artifactExporter.exportSchemaSnapshot(snapshot, engineVersion);
            requireRepeatable("schema:" + snapshot.context().dbId(), first, second);
            rejectConnectionMarkers(first.fileName(), first.bytes());
            schemaArtifacts.put(snapshot.context().dbId(), first);
        }

        BirdEvaluationArtifactExporter.ExportedArtifact toolSchema =
                artifactExporter.exportToolSchema(callbacks);
        requireRepeatable(
                "tool_schema",
                toolSchema,
                artifactExporter.exportToolSchema(callbacks));
        rejectConnectionMarkers(toolSchema.fileName(), toolSchema.bytes());
        validateToolSchema(toolSchema);

        BirdEvaluationArtifactExporter.ExportedArtifact targetMap =
                artifactExporter.exportSubsetTargetMap(
                        lockedSubset.sourcePath(),
                        lockedSubset.sizeBytes(),
                        lockedSubset.sha256(),
                        lockedSubset.rows());
        requireRepeatable(
                "target_map",
                targetMap,
                artifactExporter.exportSubsetTargetMap(
                        lockedSubset.sourcePath(),
                        lockedSubset.sizeBytes(),
                        lockedSubset.sha256(),
                        lockedSubset.rows()));
        rejectConnectionMarkers(targetMap.fileName(), targetMap.bytes());
        validateTargetMap(targetMap);

        ObjectNode precheck = buildPrecheck(
                ordered,
                expectationsByDb,
                lockedSubset,
                schemaArtifacts,
                toolSchema,
                targetMap);
        byte[] precheckBytes = serialize(precheck).getBytes(StandardCharsets.UTF_8);
        rejectConnectionMarkers(PRECHECK_FILE_NAME, precheckBytes);

        Map<String, byte[]> files = new LinkedHashMap<>();
        for (EvaluationSchemaSnapshot snapshot : ordered) {
            BirdEvaluationArtifactExporter.ExportedArtifact artifact =
                    schemaArtifacts.get(snapshot.context().dbId());
            files.put(artifact.fileName(), artifact.bytes());
        }
        files.put(toolSchema.fileName(), toolSchema.bytes());
        files.put(targetMap.fileName(), targetMap.bytes());
        files.put(PRECHECK_FILE_NAME, precheckBytes);

        Path output = outputDirectory.toAbsolutePath().normalize();
        ensureOutputIsAvailable(output, files.keySet());
        Files.createDirectories(output);

        List<WrittenArtifact> written = new ArrayList<>();
        for (Map.Entry<String, byte[]> entry : files.entrySet()) {
            String role = roleForFile(entry.getKey(), ordered, schemaArtifacts);
            String hash = sha256Hex(entry.getValue());
            Files.write(
                    output.resolve(entry.getKey()),
                    entry.getValue(),
                    java.nio.file.StandardOpenOption.CREATE_NEW,
                    java.nio.file.StandardOpenOption.WRITE);
            written.add(new WrittenArtifact(
                    role,
                    entry.getKey(),
                    entry.getValue().length,
                    hash));
        }

        return new BundleResult(
                output,
                List.copyOf(written),
                precheckBytes.length,
                sha256Hex(precheckBytes));
    }

    private List<EvaluationSchemaSnapshot> validateSnapshotsAndExpectations(
            List<EvaluationSchemaSnapshot> snapshots,
            List<TargetExpectation> expectations) {
        Objects.requireNonNull(snapshots, "snapshots 不能为空");
        if (snapshots.size() != EXPECTED_TARGET_COUNT) {
            throw new IllegalArgumentException(
                    "必须恰好提供 " + EXPECTED_TARGET_COUNT
                            + " 个 Schema 快照，实际为 " + snapshots.size());
        }
        Objects.requireNonNull(expectations, "expectations 不能为空");
        if (expectations.size() != EXPECTED_TARGET_COUNT) {
            throw new IllegalArgumentException(
                    "必须恰好提供 " + EXPECTED_TARGET_COUNT
                            + " 个目标预期，实际为 " + expectations.size());
        }

        Set<String> dbIds = new HashSet<>();
        Set<String> targetIds = new HashSet<>();
        for (EvaluationSchemaSnapshot snapshot : snapshots) {
            Objects.requireNonNull(snapshot, "Schema 快照不能为空");
            if (!dbIds.add(snapshot.context().dbId())) {
                throw new IllegalArgumentException(
                        "Schema 快照 db_id 重复：" + snapshot.context().dbId());
            }
            if (!targetIds.add(snapshot.context().targetId())) {
                throw new IllegalArgumentException(
                        "Schema 快照 target_id 重复："
                                + snapshot.context().targetId());
            }
        }
        for (TargetExpectation expectation : expectations) {
            Objects.requireNonNull(expectation, "目标预期不能为空");
        }

        return snapshots.stream()
                .sorted(Comparator.comparing(
                        snapshot -> snapshot.context().dbId()))
                .toList();
    }

    private static void validateSubsetMatchesSnapshots(
            Map<String, EvaluationSchemaSnapshot> snapshotsByDb,
            BirdEvaluationSubsetReader.LockedSubset subset) {
        if (!snapshotsByDb.keySet().equals(subset.countsByDb().keySet())) {
            throw new IllegalArgumentException(
                    "子集 db_id 与 Schema 快照不一致：snapshots="
                            + snapshotsByDb.keySet() + ", subset="
                            + subset.countsByDb().keySet());
        }
        for (BirdEvaluationArtifactExporter.SubsetTargetRow row : subset.rows()) {
            EvaluationSchemaSnapshot snapshot = snapshotsByDb.get(row.dbId());
            if (snapshot == null) {
                throw new IllegalArgumentException(
                        "子集引用了未提供的 db_id：" + row.dbId());
            }
            if (!snapshot.context().targetId().equals(row.targetId())) {
                throw new IllegalArgumentException(
                        "子集 target_id 与 Schema 快照不一致：" + row.targetId()
                                + " != " + snapshot.context().targetId());
            }
        }
    }

    private static void validateExpectedStructure(
            EvaluationSchemaSnapshot snapshot,
            TargetExpectation expectation) {
        if (!expectation.targetId().equals(snapshot.context().targetId())) {
            throw new IllegalArgumentException(
                    "目标预期 target_id 不一致：" + expectation.targetId()
                            + " != " + snapshot.context().targetId());
        }
        if (!expectation.dbId().equals(snapshot.context().dbId())) {
            throw new IllegalArgumentException(
                    "目标预期 db_id 不一致：" + expectation.dbId()
                            + " != " + snapshot.context().dbId());
        }
        if (!expectation.artifactPolicy().equals(snapshot.artifactPolicy())) {
            throw new IllegalArgumentException(
                    "目标预期 artifactPolicy 不一致：" + expectation.artifactPolicy()
                            + " != " + snapshot.artifactPolicy());
        }

        Mschema schema = snapshot.schema();
        if (schema.tables().size() != expectation.tableCount()) {
            throw new IllegalArgumentException(
                    "表数量不符合目标预期：" + snapshot.context().dbId()
                            + " expected=" + expectation.tableCount()
                            + ", actual=" + schema.tables().size());
        }
        if (columnCount(schema) != expectation.columnCount()) {
            throw new IllegalArgumentException(
                    "列数量不符合目标预期：" + snapshot.context().dbId()
                            + " expected=" + expectation.columnCount()
                            + ", actual=" + columnCount(schema));
        }
        if (schema.foreignKeys().size() != expectation.foreignKeyCount()) {
            throw new IllegalArgumentException(
                    "外键数量不符合目标预期：" + snapshot.context().dbId()
                            + " expected=" + expectation.foreignKeyCount()
                            + ", actual=" + schema.foreignKeys().size());
        }
        if (describedFieldCount(schema) != expectation.describedFieldCount()) {
            throw new IllegalArgumentException(
                    "有描述字段数量不符合目标预期：" + snapshot.context().dbId()
                            + " expected=" + expectation.describedFieldCount()
                            + ", actual=" + describedFieldCount(schema));
        }
    }

    private void validateToolSchema(
            BirdEvaluationArtifactExporter.ExportedArtifact artifact) {
        JsonNode root = readJson(artifact);
        if (root.path("tool_count").asInt() != EXPECTED_TOOL_COUNT
                || root.path("tools").size() != EXPECTED_TOOL_COUNT) {
            throw new IllegalArgumentException("工具 Schema 不是四个工具");
        }
    }

    private void validateTargetMap(
            BirdEvaluationArtifactExporter.ExportedArtifact artifact) {
        JsonNode root = readJson(artifact);
        JsonNode rows = root.path("rows");
        if (!rows.isArray() || rows.size() != 20) {
            throw new IllegalArgumentException("目标映射必须恰好为 20 行");
        }
        for (JsonNode row : rows) {
            Set<String> actualFields = new LinkedHashSet<>();
            row.fieldNames().forEachRemaining(actualFields::add);
            if (!TARGET_MAP_FIELDS.equals(actualFields)) {
                throw new IllegalArgumentException(
                        "目标映射字段不安全：" + actualFields);
            }
        }
        String text = new String(artifact.bytes(), StandardCharsets.UTF_8);
        for (String marker : FORBIDDEN_MAP_MARKERS) {
            if (text.contains(marker)) {
                throw new IllegalArgumentException(
                        "目标映射包含禁止材料标记：" + marker);
            }
        }
    }

    private ObjectNode buildPrecheck(
            List<EvaluationSchemaSnapshot> ordered,
            Map<String, TargetExpectation> expectationsByDb,
            BirdEvaluationSubsetReader.LockedSubset subset,
            Map<String, BirdEvaluationArtifactExporter.ExportedArtifact>
                    schemaArtifacts,
            BirdEvaluationArtifactExporter.ExportedArtifact toolSchema,
            BirdEvaluationArtifactExporter.ExportedArtifact targetMap) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("artifact_schema_version", PRECHECK_ARTIFACT_VERSION);
        root.put("ok", true);
        root.put(
                "scope",
                "artifact-structure-only; database metadata must be verified by "
                        + "the environment-gated export run");
        root.put("subset_path", subset.sourcePath());
        root.put("subset_size_bytes", subset.sizeBytes());
        root.put("subset_sha256", subset.sha256());
        root.put("subset_row_count", subset.rowCount());
        ObjectNode subsetCounts = root.putObject("subset_counts_by_db");
        subset.countsByDb().forEach(subsetCounts::put);

        ArrayNode targets = root.putArray("targets");
        for (EvaluationSchemaSnapshot snapshot : ordered) {
            TargetExpectation expectation =
                    expectationsByDb.get(snapshot.context().dbId());
            BirdEvaluationArtifactExporter.ExportedArtifact artifact =
                    schemaArtifacts.get(snapshot.context().dbId());
            Mschema schema = snapshot.schema();
            ObjectNode target = targets.addObject();
            target.put("target_id", snapshot.context().targetId());
            target.put("db_id", snapshot.context().dbId());
            target.put("artifact_policy", snapshot.artifactPolicy());
            target.put("schema_hash", snapshot.schemaHash());
            target.put("snapshot_file", artifact.fileName());
            target.put("snapshot_size_bytes", artifact.sizeBytes());
            target.put("snapshot_sha256", artifact.sha256());
            target.put("expected_table_count", expectation.tableCount());
            target.put("table_count", schema.tables().size());
            target.put("expected_column_count", expectation.columnCount());
            target.put("column_count", columnCount(schema));
            target.put("expected_foreign_key_count", expectation.foreignKeyCount());
            target.put("foreign_key_count", schema.foreignKeys().size());
            target.put(
                    "expected_described_field_count",
                    expectation.describedFieldCount());
            target.put("described_field_count", describedFieldCount(schema));
            target.put("fields_with_examples", fieldsWithExamples(schema));
            target.put("example_value_count", exampleValueCount(schema));
            ArrayNode tableNames = target.putArray("table_names");
            schema.tables().keySet().stream().sorted().forEach(tableNames::add);
        }

        ObjectNode toolSchemaNode = root.putObject("tool_schema");
        toolSchemaNode.put("file_name", toolSchema.fileName());
        toolSchemaNode.put("size_bytes", toolSchema.sizeBytes());
        toolSchemaNode.put("sha256", toolSchema.sha256());
        toolSchemaNode.put("tool_count", EXPECTED_TOOL_COUNT);

        ObjectNode targetMapNode = root.putObject("target_map");
        targetMapNode.put("file_name", targetMap.fileName());
        targetMapNode.put("size_bytes", targetMap.sizeBytes());
        targetMapNode.put("sha256", targetMap.sha256());
        targetMapNode.put("row_count", subset.rowCount());
        ObjectNode mapCounts = targetMapNode.putObject("counts_by_db");
        subset.countsByDb().forEach(mapCounts::put);

        ObjectNode checks = root.putObject("checks");
        checks.put("exactly_two_distinct_targets", "PASS");
        checks.put("subset_matches_snapshots", "PASS");
        checks.put("expected_structure", "PASS");
        checks.put("distinct_schema_hashes", "PASS");
        checks.put("schema_artifact_repeatability", "PASS");
        checks.put("tool_schema_repeatability", "PASS");
        checks.put("target_map_repeatability", "PASS");
        checks.put("target_map_safe_fields", "PASS");
        checks.put("tool_schema_four_tools", "PASS");
        checks.put("no_connection_details", "PASS");
        checks.put("no_question_or_gold_fields", "PASS");
        return root;
    }

    private static void rejectConnectionMarkers(String role, byte[] bytes) {
        String text = new String(bytes, StandardCharsets.UTF_8);
        for (String marker : CONNECTION_MARKERS) {
            if (text.contains(marker)) {
                throw new IllegalArgumentException(
                        role + " 包含连接细节标记：" + marker);
            }
        }
    }

    private static void requireRepeatable(
            String role,
            BirdEvaluationArtifactExporter.ExportedArtifact first,
            BirdEvaluationArtifactExporter.ExportedArtifact second) {
        if (!Arrays.equals(first.bytes(), second.bytes())
                || !first.sha256().equals(second.sha256())) {
            throw new IllegalStateException(role + " 重复导出结果不一致");
        }
    }

    private JsonNode readJson(
            BirdEvaluationArtifactExporter.ExportedArtifact artifact) {
        try {
            return objectMapper.readTree(artifact.bytes());
        } catch (IOException e) {
            throw new IllegalArgumentException(
                    artifact.fileName() + " 不是有效 JSON", e);
        }
    }

    private String serialize(JsonNode root) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(root)
                    .replace("\r\n", "\n")
                    .replace('\r', '\n');
            return json.endsWith("\n") ? json : json + "\n";
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("无法生成确定性预检查 JSON", e);
        }
    }

    private static void ensureOutputIsAvailable(
            Path output,
            Set<String> fileNames) throws IOException {
        for (String fileName : fileNames) {
            if (!isSafeFileName(fileName)) {
                throw new IllegalArgumentException("产物文件名不安全：" + fileName);
            }
        }
        if (Files.exists(output) && !Files.isDirectory(output)) {
            throw new IllegalArgumentException("输出路径不是目录：" + output);
        }
        for (String fileName : fileNames) {
            if (Files.exists(output.resolve(fileName))) {
                throw new IllegalStateException("产物已存在，拒绝覆盖：" + fileName);
            }
        }
    }

    private static boolean isSafeFileName(String fileName) {
        return !fileName.isBlank()
                && !fileName.contains("/")
                && !fileName.contains("\\")
                && !fileName.contains("..");
    }

    private static String roleForFile(
            String fileName,
            List<EvaluationSchemaSnapshot> ordered,
            Map<String, BirdEvaluationArtifactExporter.ExportedArtifact>
                    schemaArtifacts) {
        if (PRECHECK_FILE_NAME.equals(fileName)) {
            return "precheck";
        }
        if ("bird-four-tools.schema.json".equals(fileName)) {
            return "tool_schema";
        }
        if ("subset-20.target-map.json".equals(fileName)) {
            return "target_map";
        }
        for (EvaluationSchemaSnapshot snapshot : ordered) {
            if (schemaArtifacts.get(snapshot.context().dbId())
                    .fileName().equals(fileName)) {
                return "schema:" + snapshot.context().dbId();
            }
        }
        throw new IllegalArgumentException("未知产物文件名：" + fileName);
    }

    private static int columnCount(Mschema schema) {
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

    private static int fieldsWithExamples(Mschema schema) {
        return (int) schema.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.examples().isEmpty())
                .count();
    }

    private static int exampleValueCount(Mschema schema) {
        return schema.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .mapToInt(field -> field.examples().size())
                .sum();
    }

    private static String sha256Hex(byte[] bytes) {
        try {
            return java.util.HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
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

    public record TargetExpectation(
            String targetId,
            String dbId,
            String artifactPolicy,
            int tableCount,
            int columnCount,
            int foreignKeyCount,
            int describedFieldCount) {

        public TargetExpectation {
            targetId = requireText(targetId, "targetId");
            dbId = requireText(dbId, "dbId");
            artifactPolicy = requireText(artifactPolicy, "artifactPolicy");
            if (tableCount <= 0 || columnCount <= 0
                    || foreignKeyCount < 0 || describedFieldCount < 0) {
                throw new IllegalArgumentException("目标预期的结构计数非法");
            }
        }
    }

    public record WrittenArtifact(
            String role,
            String fileName,
            long sizeBytes,
            String sha256) {

        public WrittenArtifact {
            role = requireText(role, "role");
            fileName = requireText(fileName, "fileName");
            if (!isSafeFileName(fileName)) {
                throw new IllegalArgumentException("fileName 不安全");
            }
            if (sizeBytes <= 0) {
                throw new IllegalArgumentException("sizeBytes 必须大于 0");
            }
            sha256 = requireSha256(sha256);
        }
    }

    public record BundleResult(
            Path outputDirectory,
            List<WrittenArtifact> artifacts,
            long precheckSizeBytes,
            String precheckSha256) {

        public BundleResult {
            outputDirectory = Objects.requireNonNull(
                    outputDirectory, "outputDirectory 不能为空");
            artifacts = List.copyOf(
                    Objects.requireNonNull(artifacts, "artifacts 不能为空"));
            if (artifacts.size() != 5) {
                throw new IllegalArgumentException("一个 bundle 必须包含五个产物");
            }
            if (precheckSizeBytes <= 0) {
                throw new IllegalArgumentException("precheckSizeBytes 必须大于 0");
            }
            precheckSha256 = requireSha256(precheckSha256);
        }
    }
}
