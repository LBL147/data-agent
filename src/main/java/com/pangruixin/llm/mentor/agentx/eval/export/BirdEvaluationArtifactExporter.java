package com.pangruixin.llm.mentor.agentx.eval.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.agent.BirdEvaluationToolset;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Exports safe, deterministic BIRD evaluation artifacts for one accepted dataset.
 *
 * <p>The exporter never serializes {@link EvaluationSchemaSnapshot#context()}
 * directly. Only stable target metadata and prompt-visible schema content are
 * copied into the artifact, so JDBC URLs, account names and password-file
 * paths cannot leak into the export.</p>
 */
public final class BirdEvaluationArtifactExporter {

    public static final String SCHEMA_ARTIFACT_VERSION =
            "bird-evaluation-schema-snapshot-v1";
    public static final String TOOL_SCHEMA_ARTIFACT_VERSION =
            "bird-four-tools-schema-v1";
    public static final String TARGET_MAP_ARTIFACT_VERSION =
            "bird-subset-20-target-map-v1";

    private static final String TOOLSET_NAME = "bird-mini-dev";
    private static final int EXPECTED_SUBSET_SIZE = 20;
    private static final int EXPECTED_DB_COUNT = 2;
    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");
    private static final Set<String> DIFFICULTIES =
            Set.of("challenging", "moderate", "simple");
    private static final Set<String> FORBIDDEN_TOOL_PROPERTIES = Set.of(
            "userid", "targetid", "dbid", "password", "passwordfile", "jdbcurl");

    private final ObjectMapper objectMapper;

    public BirdEvaluationArtifactExporter() {
        this.objectMapper = new ObjectMapper();
    }

    public ExportedArtifact exportSchemaSnapshot(
            EvaluationSchemaSnapshot snapshot,
            String engineVersion) {
        Objects.requireNonNull(snapshot, "snapshot 不能为空");
        String resolvedEngineVersion = requireText(engineVersion, "engineVersion");
        Mschema schema = snapshot.schema();
        if (!snapshot.schemaHash().equals(
                com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaHasher
                        .hash(schema))) {
            throw new IllegalArgumentException("snapshot.schemaHash 与 Schema 内容不一致");
        }

        int columnCount = 0;
        int fieldsWithExamples = 0;
        int exampleValueCount = 0;
        for (Mschema.TableDef table : schema.tables().values()) {
            columnCount += table.fields().size();
            for (Mschema.FieldDef field : table.fields().values()) {
                if (!field.examples().isEmpty()) {
                    fieldsWithExamples++;
                }
                exampleValueCount += field.examples().size();
            }
        }

        ObjectNode root = objectMapper.createObjectNode();
        root.put("artifact_schema_version", SCHEMA_ARTIFACT_VERSION);
        root.put("target_id", snapshot.context().targetId());
        root.put("db_id", snapshot.context().dbId());
        root.put("catalog_id", snapshot.context().target().schema().catalogId());
        root.put("data_revision", snapshot.context().target().schema().dataRevision());
        root.put("engine_version", resolvedEngineVersion);
        root.put("artifact_policy", snapshot.artifactPolicy());
        root.put("schema_hash", snapshot.schemaHash());
        root.put("table_count", schema.tables().size());
        root.put("column_count", columnCount);
        root.put("foreign_key_count", schema.foreignKeys().size());
        root.put("fields_with_examples", fieldsWithExamples);
        root.put("example_value_count", exampleValueCount);
        root.set("schema", schemaNode(schema));

        byte[] bytes = serialize(root);
        return new ExportedArtifact(
                snapshot.context().dbId() + ".snapshot.json",
                bytes,
                sha256Hex(bytes));
    }

    public ExportedArtifact exportToolSchema(
            List<? extends ToolCallback> callbacks) {
        Objects.requireNonNull(callbacks, "callbacks 不能为空");
        if (callbacks.size() != BirdEvaluationToolset.TOOL_NAMES.size()) {
            throw new IllegalArgumentException(
                    "工具数量必须严格为 " + BirdEvaluationToolset.TOOL_NAMES.size());
        }

        List<ToolDefinition> definitions = callbacks.stream()
                .map(callback -> Objects.requireNonNull(
                        callback, "ToolCallback 不能为空").getToolDefinition())
                .map(definition -> Objects.requireNonNull(
                        definition, "ToolDefinition 不能为空"))
                .sorted(Comparator.comparing(ToolDefinition::name))
                .toList();

        Set<String> names = definitions.stream()
                .map(ToolDefinition::name)
                .collect(java.util.stream.Collectors.toSet());
        if (!names.equals(BirdEvaluationToolset.TOOL_NAMES)) {
            throw new IllegalArgumentException(
                    "工具名必须严格为 " + BirdEvaluationToolset.TOOL_NAMES
                            + "，实际为 " + names);
        }

        ObjectNode root = objectMapper.createObjectNode();
        root.put("artifact_schema_version", TOOL_SCHEMA_ARTIFACT_VERSION);
        root.put("toolset", TOOLSET_NAME);
        root.put("tool_count", definitions.size());
        ArrayNode tools = root.putArray("tools");
        for (ToolDefinition definition : definitions) {
            ObjectNode tool = tools.addObject();
            tool.put("name", requireText(definition.name(), "tool.name"));
            tool.put("description",
                    requireText(definition.description(), "tool.description"));
            JsonNode inputSchema = parseInputSchema(definition);
            validateToolProperties(definition.name(), inputSchema);
            tool.set("input_schema", inputSchema);
        }

        byte[] bytes = serialize(root);
        return new ExportedArtifact(
                "bird-four-tools.schema.json",
                bytes,
                sha256Hex(bytes));
    }

    public ExportedArtifact exportSubsetTargetMap(
            String subsetPath,
            long subsetSizeBytes,
            String subsetSha256,
            List<SubsetTargetRow> rows) {
        String resolvedSubsetPath = requireText(subsetPath, "subsetPath");
        if (subsetSizeBytes <= 0) {
            throw new IllegalArgumentException("subsetSizeBytes 必须大于 0");
        }
        String resolvedSubsetHash = requireSha256(subsetSha256);
        Objects.requireNonNull(rows, "rows 不能为空");
        if (rows.size() != EXPECTED_SUBSET_SIZE) {
            throw new IllegalArgumentException(
                    "子集必须恰好为 " + EXPECTED_SUBSET_SIZE + " 题，实际为 " + rows.size());
        }

        Set<Integer> questionIds = new java.util.HashSet<>();
        Map<String, Integer> countsByDb = new TreeMap<>();
        for (SubsetTargetRow row : rows) {
            Objects.requireNonNull(row, "SubsetTargetRow 不能为空");
            if (!questionIds.add(row.questionId())) {
                throw new IllegalArgumentException(
                        "question_id 重复：" + row.questionId());
            }
            if (!row.targetId().endsWith("/" + row.dbId())) {
                throw new IllegalArgumentException(
                        "target_id 与 db_id 不匹配：" + row.targetId()
                                + " / " + row.dbId());
            }
            countsByDb.merge(row.dbId(), 1, Integer::sum);
        }
        if (countsByDb.size() != EXPECTED_DB_COUNT) {
            throw new IllegalArgumentException(
                    "子集必须覆盖 " + EXPECTED_DB_COUNT + " 个 db_id");
        }

        ObjectNode root = objectMapper.createObjectNode();
        root.put("artifact_schema_version", TARGET_MAP_ARTIFACT_VERSION);
        root.put("subset_path", resolvedSubsetPath);
        root.put("subset_size_bytes", subsetSizeBytes);
        root.put("subset_sha256", resolvedSubsetHash);
        root.put("row_count", rows.size());
        ObjectNode counts = root.putObject("counts_by_db");
        countsByDb.forEach(counts::put);
        ArrayNode mappingRows = root.putArray("rows");
        for (int index = 0; index < rows.size(); index++) {
            SubsetTargetRow row = rows.get(index);
            ObjectNode node = mappingRows.addObject();
            node.put("ordinal", index + 1);
            node.put("question_id", row.questionId());
            node.put("db_id", row.dbId());
            node.put("target_id", row.targetId());
            node.put("difficulty", row.difficulty());
            node.put("evidence_present", row.evidencePresent());
        }

        byte[] bytes = serialize(root);
        return new ExportedArtifact(
                "subset-20.target-map.json",
                bytes,
                sha256Hex(bytes));
    }

    public Path write(ExportedArtifact artifact, Path destination) throws IOException {
        Objects.requireNonNull(artifact, "artifact 不能为空");
        Path resolved = Objects.requireNonNull(
                destination, "destination 不能为空").toAbsolutePath().normalize();
        Path parent = resolved.getParent();
        if (parent == null) {
            throw new IllegalArgumentException("destination 必须包含父目录");
        }
        Files.createDirectories(parent);
        Files.write(
                resolved,
                artifact.bytes(),
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
        return resolved;
    }

    private ObjectNode schemaNode(Mschema schema) {
        ObjectNode schemaNode = objectMapper.createObjectNode();
        schemaNode.put("db_id", schema.dbId());

        ObjectNode tablesNode = schemaNode.putObject("tables");
        schema.tables().keySet().stream().sorted().forEach(tableName -> {
            Mschema.TableDef table = schema.tables().get(tableName);
            ObjectNode tableNode = tablesNode.putObject(tableName);
            tableNode.put("comment", safe(table.comment()));
            ObjectNode fieldsNode = tableNode.putObject("fields");
            table.fields().keySet().stream().sorted().forEach(fieldName -> {
                Mschema.FieldDef field = table.fields().get(fieldName);
                ObjectNode fieldNode = fieldsNode.putObject(fieldName);
                fieldNode.put("type", safe(field.type()));
                fieldNode.put("primary_key", field.primaryKey());
                fieldNode.put("nullable", field.nullable());
                fieldNode.put("comment", safe(field.comment()));
                ArrayNode examples = fieldNode.putArray("examples");
                field.examples().stream()
                        .map(BirdEvaluationArtifactExporter::safe)
                        .sorted()
                        .forEach(examples::add);
            });
        });

        List<Mschema.FkDef> foreignKeys = new ArrayList<>(schema.foreignKeys());
        foreignKeys.sort(Comparator
                .comparing((Mschema.FkDef fk) -> safe(fk.table()))
                .thenComparing(fk -> safe(fk.column()))
                .thenComparing(fk -> safe(fk.refTable()))
                .thenComparing(fk -> safe(fk.refColumn())));
        ArrayNode foreignKeysNode = schemaNode.putArray("foreign_keys");
        for (Mschema.FkDef foreignKey : foreignKeys) {
            ObjectNode node = foreignKeysNode.addObject();
            node.put("table", safe(foreignKey.table()));
            node.put("column", safe(foreignKey.column()));
            node.put("ref_table", safe(foreignKey.refTable()));
            node.put("ref_column", safe(foreignKey.refColumn()));
        }
        return schemaNode;
    }

    private JsonNode parseInputSchema(ToolDefinition definition) {
        String rawSchema = requireText(
                definition.inputSchema(), "tool.inputSchema");
        try {
            JsonNode inputSchema = objectMapper.readTree(rawSchema);
            if (inputSchema == null || !inputSchema.isObject()) {
                throw new IllegalArgumentException(
                        "工具输入 Schema 必须是 JSON object：" + definition.name());
            }
            return inputSchema;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "工具输入 Schema 不是有效 JSON：" + definition.name(), e);
        }
    }

    private static void validateToolProperties(
            String toolName,
            JsonNode inputSchema) {
        JsonNode properties = inputSchema.path("properties");
        if (!properties.isObject()) {
            return;
        }
        Iterator<Map.Entry<String, JsonNode>> fields = properties.fields();
        while (fields.hasNext()) {
            String propertyName = fields.next().getKey();
            String normalized = propertyName.toLowerCase(Locale.ROOT);
            if (FORBIDDEN_TOOL_PROPERTIES.contains(normalized)) {
                throw new IllegalArgumentException(
                        "工具 " + toolName + " 暴露了禁止参数：" + propertyName);
            }
        }
    }

    private byte[] serialize(JsonNode root) {
        try {
            String json = objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValueAsString(root)
                    .replace("\r\n", "\n")
                    .replace('\r', '\n');
            if (!json.endsWith("\n")) {
                json += "\n";
            }
            return json.getBytes(StandardCharsets.UTF_8);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("无法生成确定性 JSON 产物", e);
        }
    }

    private static String requireSha256(String value) {
        String hash = requireText(value, "sha256").toLowerCase(Locale.ROOT);
        if (!SHA_256.matcher(hash).matches()) {
            throw new IllegalArgumentException("sha256 必须是 64 位十六进制");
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

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static String sha256Hex(byte[] bytes) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("JVM 不支持 SHA-256", e);
        }
    }

    public record SubsetTargetRow(
            int questionId,
            String dbId,
            String targetId,
            String difficulty,
            boolean evidencePresent) {

        public SubsetTargetRow {
            if (questionId < 0) {
                throw new IllegalArgumentException("questionId 不能小于 0");
            }
            dbId = requireText(dbId, "dbId");
            targetId = requireText(targetId, "targetId");
            difficulty = requireText(difficulty, "difficulty");
            if (!DIFFICULTIES.contains(difficulty)) {
                throw new IllegalArgumentException(
                        "difficulty 必须是 " + DIFFICULTIES);
            }
        }
    }

    public record ExportedArtifact(
            String fileName,
            byte[] bytes,
            String sha256) {

        public ExportedArtifact {
            fileName = requireText(fileName, "fileName");
            bytes = Objects.requireNonNull(bytes, "bytes 不能为空").clone();
            if (bytes.length == 0) {
                throw new IllegalArgumentException("bytes 不能为空");
            }
            String actualHash = sha256Hex(bytes);
            String expectedHash = requireSha256(sha256);
            if (!actualHash.equals(expectedHash)) {
                throw new IllegalArgumentException("sha256 与产物字节不一致");
            }
            sha256 = expectedHash;
        }

        @Override
        public byte[] bytes() {
            return bytes.clone();
        }

        public int sizeBytes() {
            return bytes.length;
        }
    }
}
