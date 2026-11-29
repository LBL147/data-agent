package com.pangruixin.llm.mentor.agentx.eval.export;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.export.BirdEvaluationArtifactBundleExporter.TargetExpectation;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescription;
import com.pangruixin.llm.mentor.agentx.eval.schema.BirdSchemaDescriptionCatalog;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSamplePolicy;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Performs the database-metadata parity check that precedes a real artifact export.
 *
 * <p>The bundle exporter intentionally validates the shape of already-built
 * snapshots. This class adds the missing check against the locked official
 * Schema file: table and field sets, normalized column types, primary keys,
 * foreign keys, descriptions, and controlled sample budgets. It never opens a
 * database and never serializes a connection context.</p>
 */
public final class BirdEvaluationArtifactBundlePrecheck {

    public static final String CONTRACT_VERSION =
            "bird-artifact-bundle-precheck-v1";
    private static final int EXPECTED_TARGET_COUNT = 2;
    private static final int EXPECTED_SUBSET_ROWS = 20;
    private static final Set<String> EXPECTED_DB_IDS =
            Set.of("formula_1", "student_club");
    private static final Map<String, Integer> EXPECTED_SUBSET_COUNTS =
            Map.of("formula_1", 10, "student_club", 10);
    private static final String EXPECTED_ARTIFACT_POLICY =
            EvaluationSchemaSnapshot
                    .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1;
    private static final String EXPECTED_ENGINE_VERSION = "mysql-8.4.0";

    private final EvaluationSamplePolicy samplePolicy;

    public BirdEvaluationArtifactBundlePrecheck() {
        this(EvaluationSamplePolicy.DEFAULT);
    }

    public BirdEvaluationArtifactBundlePrecheck(
            EvaluationSamplePolicy samplePolicy) {
        this.samplePolicy = Objects.requireNonNull(
                samplePolicy, "samplePolicy 不能为空");
    }

    public PrecheckResult check(
            List<EvaluationSchemaSnapshot> snapshots,
            BirdSchemaDescriptionCatalog officialDescriptions,
            BirdEvaluationSubsetReader.LockedSubset subset,
            List<TargetExpectation> expectations) {
        Objects.requireNonNull(snapshots, "snapshots 不能为空");
        Objects.requireNonNull(officialDescriptions, "officialDescriptions 不能为空");
        Objects.requireNonNull(subset, "subset 不能为空");
        Objects.requireNonNull(expectations, "expectations 不能为空");

        if (snapshots.size() != EXPECTED_TARGET_COUNT) {
            throw new IllegalArgumentException(
                    "预检查必须恰好提供 " + EXPECTED_TARGET_COUNT
                            + " 个 Schema 快照，实际为 " + snapshots.size());
        }
        if (expectations.size() != EXPECTED_TARGET_COUNT) {
            throw new IllegalArgumentException(
                    "预检查必须恰好提供 " + EXPECTED_TARGET_COUNT
                            + " 个目标预期，实际为 " + expectations.size());
        }

        Map<String, EvaluationSchemaSnapshot> snapshotsByDb = new TreeMap<>();
        Set<String> targetIds = new HashSet<>();
        for (EvaluationSchemaSnapshot snapshot : snapshots) {
            Objects.requireNonNull(snapshot, "Schema 快照不能为空");
            String dbId = snapshot.context().dbId();
            if (snapshotsByDb.putIfAbsent(dbId, snapshot) != null) {
                throw new IllegalArgumentException("Schema 快照 db_id 重复：" + dbId);
            }
            if (!targetIds.add(snapshot.context().targetId())) {
                throw new IllegalArgumentException(
                        "Schema 快照 target_id 重复："
                                + snapshot.context().targetId());
            }
        }

        Map<String, TargetExpectation> expectationsByDb = new TreeMap<>();
        for (TargetExpectation expectation : expectations) {
            Objects.requireNonNull(expectation, "目标预期不能为空");
            if (expectationsByDb.putIfAbsent(
                    expectation.dbId(), expectation) != null) {
                throw new IllegalArgumentException(
                        "目标预期 db_id 重复：" + expectation.dbId());
            }
        }

        List<String> mismatches = new ArrayList<>();
        if (!snapshotsByDb.keySet().equals(EXPECTED_DB_IDS)) {
            mismatches.add(
                    "目标 db_id 必须严格为 " + EXPECTED_DB_IDS
                            + "，实际为 " + snapshotsByDb.keySet());
        }
        if (!expectationsByDb.keySet().equals(snapshotsByDb.keySet())) {
            mismatches.add(
                    "目标预期 db_id 与快照不一致：expectations="
                            + expectationsByDb.keySet() + ", snapshots="
                            + snapshotsByDb.keySet());
        }
        if (!subset.countsByDb().equals(EXPECTED_SUBSET_COUNTS)) {
            mismatches.add(
                    "20 题子集必须为 formula_1=10、student_club=10，实际为 "
                            + subset.countsByDb());
        }
        if (!snapshotsByDb.keySet().equals(subset.countsByDb().keySet())) {
            mismatches.add(
                    "子集 db_id 与快照不一致：subset=" + subset.countsByDb().keySet()
                            + ", snapshots=" + snapshotsByDb.keySet());
        }
        for (BirdEvaluationArtifactExporter.SubsetTargetRow row : subset.rows()) {
            EvaluationSchemaSnapshot snapshot = snapshotsByDb.get(row.dbId());
            if (snapshot == null) {
                mismatches.add("子集引用了未提供的 db_id：" + row.dbId());
            } else if (!snapshot.context().targetId().equals(row.targetId())) {
                mismatches.add(
                        "子集 target_id 与快照不一致：" + row.targetId()
                                + " != " + snapshot.context().targetId());
            }
        }

        if (snapshotsByDb.size() == EXPECTED_TARGET_COUNT) {
            List<String> hashes = snapshotsByDb.values().stream()
                    .map(EvaluationSchemaSnapshot::schemaHash)
                    .toList();
            if (hashes.get(0).equals(hashes.get(1))) {
                mismatches.add("两个目标的 Schema hash 不能相同");
            }
        }

        List<TargetCheck> targetChecks = new ArrayList<>();
        for (Map.Entry<String, EvaluationSchemaSnapshot> entry
                : snapshotsByDb.entrySet()) {
            EvaluationSchemaSnapshot snapshot = entry.getValue();
            TargetExpectation expectation = expectationsByDb.get(entry.getKey());
            BirdSchemaDescription official =
                    officialDescriptions.select(entry.getKey());
            TargetCheck targetCheck = checkTarget(
                    snapshot, expectation, official);
            targetChecks.add(targetCheck);
            for (String mismatch : targetCheck.mismatches()) {
                mismatches.add(entry.getKey() + "：" + mismatch);
            }
        }

        return new PrecheckResult(
                CONTRACT_VERSION,
                mismatches.isEmpty(),
                subset.sourcePath(),
                subset.sizeBytes(),
                subset.sha256(),
                subset.rowCount(),
                subset.countsByDb(),
                List.copyOf(targetChecks),
                List.copyOf(mismatches));
    }

    private TargetCheck checkTarget(
            EvaluationSchemaSnapshot snapshot,
            TargetExpectation expectation,
            BirdSchemaDescription official) {
        List<String> mismatches = new ArrayList<>();
        Mschema schema = snapshot.schema();

        if (expectation == null) {
            mismatches.add("缺少目标预期");
        } else {
            if (!expectation.targetId().equals(snapshot.context().targetId())) {
                mismatches.add(
                        "目标预期 target_id 不一致：" + expectation.targetId()
                                + " != " + snapshot.context().targetId());
            }
            if (!expectation.dbId().equals(snapshot.context().dbId())) {
                mismatches.add(
                        "目标预期 db_id 不一致：" + expectation.dbId()
                                + " != " + snapshot.context().dbId());
            }
            if (!expectation.artifactPolicy().equals(
                    snapshot.artifactPolicy())) {
                mismatches.add(
                        "目标预期 artifactPolicy 不一致："
                                + expectation.artifactPolicy()
                                + " != " + snapshot.artifactPolicy());
            }
        }

        if (!EXPECTED_ARTIFACT_POLICY.equals(snapshot.artifactPolicy())) {
            mismatches.add(
                    "真实导出必须使用 " + EXPECTED_ARTIFACT_POLICY
                            + "，实际为 " + snapshot.artifactPolicy());
        }
        if (!EXPECTED_ENGINE_VERSION.equals(
                snapshot.context().target().schema().engineVersion())) {
            mismatches.add(
                    "目标注册引擎版本必须为 " + EXPECTED_ENGINE_VERSION
                            + "，实际为 "
                            + snapshot.context().target().schema().engineVersion());
        }

        int officialTableCount = official.tables().size();
        int officialColumnCount = officialColumnCount(official);
        int officialForeignKeyCount = officialForeignKeyCount(official);
        int officialDescribedFieldCount = officialDescribedFieldCount(official);
        int actualTableCount = schema.tables().size();
        int actualColumnCount = columnCount(schema);
        int actualForeignKeyCount = schema.foreignKeys().size();
        int actualDescribedFieldCount = describedFieldCount(schema);

        if (expectation != null) {
            if (expectation.tableCount() != officialTableCount) {
                mismatches.add(
                        "预期表数与官方 Schema 不一致：expected="
                                + expectation.tableCount()
                                + ", official=" + officialTableCount);
            }
            if (expectation.columnCount() != officialColumnCount) {
                mismatches.add(
                        "预期列数与官方 Schema 不一致：expected="
                                + expectation.columnCount()
                                + ", official=" + officialColumnCount);
            }
            if (expectation.foreignKeyCount() != officialForeignKeyCount) {
                mismatches.add(
                        "预期外键数与官方 Schema 不一致：expected="
                                + expectation.foreignKeyCount()
                                + ", official=" + officialForeignKeyCount);
            }
            if (expectation.describedFieldCount()
                    != officialDescribedFieldCount) {
                mismatches.add(
                        "预期描述字段数与官方 Schema 不一致：expected="
                                + expectation.describedFieldCount()
                                + ", official=" + officialDescribedFieldCount);
            }
            if (actualTableCount != expectation.tableCount()) {
                mismatches.add(
                        "表数不符合目标预期：expected=" + expectation.tableCount()
                                + ", actual=" + actualTableCount);
            }
            if (actualColumnCount != expectation.columnCount()) {
                mismatches.add(
                        "列数不符合目标预期：expected=" + expectation.columnCount()
                                + ", actual=" + actualColumnCount);
            }
            if (actualForeignKeyCount != expectation.foreignKeyCount()) {
                mismatches.add(
                        "外键数不符合目标预期：expected="
                                + expectation.foreignKeyCount()
                                + ", actual=" + actualForeignKeyCount);
            }
            if (actualDescribedFieldCount
                    != expectation.describedFieldCount()) {
                mismatches.add(
                        "描述字段数不符合目标预期：expected="
                                + expectation.describedFieldCount()
                                + ", actual=" + actualDescribedFieldCount);
            }
        }

        if (!schema.tables().keySet().equals(official.tables().keySet())) {
            mismatches.add(
                    "表集合与官方 Schema 不一致：actual="
                            + schema.tables().keySet()
                            + ", official=" + official.tables().keySet());
        }

        Set<Mschema.FkDef> officialForeignKeys = officialForeignKeys(official);
        if (!Set.copyOf(schema.foreignKeys()).equals(officialForeignKeys)) {
            mismatches.add("外键集合与官方 Schema 不一致");
        }

        for (Map.Entry<String, BirdSchemaDescription.Table> tableEntry
                : official.tables().entrySet()) {
            String tableName = tableEntry.getKey();
            Mschema.TableDef actualTable = schema.tables().get(tableName);
            if (actualTable == null) {
                mismatches.add("真实快照缺少官方表：" + tableName);
                continue;
            }
            BirdSchemaDescription.Table officialTable = tableEntry.getValue();
            if (!actualTable.fields().keySet().equals(
                    officialTable.fields().keySet())) {
                mismatches.add(
                        "表 " + tableName + " 的字段集合与官方 Schema 不一致");
            }

            Set<String> actualPrimaryKey = new HashSet<>();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : actualTable.fields().entrySet()) {
                if (fieldEntry.getValue().primaryKey()) {
                    actualPrimaryKey.add(fieldEntry.getKey());
                }
            }
            if (!actualPrimaryKey.equals(officialTable.primaryKey())) {
                mismatches.add(
                        "表 " + tableName + " 的主键与官方 Schema 不一致：actual="
                                + actualPrimaryKey + ", official="
                                + officialTable.primaryKey());
            }

            for (Map.Entry<String, BirdSchemaDescription.Field> fieldEntry
                    : officialTable.fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                Mschema.FieldDef actualField =
                        actualTable.fields().get(fieldName);
                if (actualField == null) {
                    mismatches.add(
                            "表 " + tableName + " 缺少官方字段：" + fieldName);
                    continue;
                }
                BirdSchemaDescription.Field officialField = fieldEntry.getValue();
                String actualType = normalizeType(actualField.type());
                String officialType = normalizeType(officialField.type());
                if (!actualType.equals(officialType)) {
                    mismatches.add(
                            "字段类型与官方 Schema 不一致："
                                    + tableName + "." + fieldName
                                    + " official=" + officialType
                                    + ", actual=" + actualType);
                }
                if (!safe(actualField.comment()).equals(
                        safe(officialField.description()))) {
                    mismatches.add(
                            "字段描述与官方 Schema 不一致："
                                    + tableName + "." + fieldName);
                }
            }
        }

        int fieldsWithExamples = fieldsWithExamples(schema);
        int exampleValueCount = exampleValueCount(schema);
        checkSampleBudget(schema, mismatches);

        return new TargetCheck(
                snapshot.context().targetId(),
                snapshot.context().dbId(),
                snapshot.context().target().schema().engineVersion(),
                snapshot.artifactPolicy(),
                snapshot.schemaHash(),
                actualTableCount,
                actualColumnCount,
                actualForeignKeyCount,
                actualDescribedFieldCount,
                officialTableCount,
                officialColumnCount,
                officialForeignKeyCount,
                officialDescribedFieldCount,
                fieldsWithExamples,
                exampleValueCount,
                typeDistribution(schema),
                List.copyOf(mismatches));
    }

    private void checkSampleBudget(
            Mschema schema,
            List<String> mismatches) {
        int total = 0;
        for (Map.Entry<String, Mschema.TableDef> tableEntry
                : schema.tables().entrySet()) {
            String tableName = tableEntry.getKey();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : tableEntry.getValue().fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                List<String> examples = fieldEntry.getValue().examples();
                if (examples.size() > samplePolicy.maxValuesPerColumn()) {
                    mismatches.add(
                            "样例值超过每列预算：" + tableName + "." + fieldName
                                    + " count=" + examples.size()
                                    + ", max=" + samplePolicy.maxValuesPerColumn());
                }
                for (String example : examples) {
                    total++;
                    if (example == null
                            || example.isBlank()
                            || example.codePointCount(0, example.length())
                            > samplePolicy.maxValueCodePoints()
                            || containsForbiddenSampleCharacter(example)) {
                        mismatches.add(
                                "样例值不符合安全/长度预算："
                                        + tableName + "." + fieldName);
                    }
                }
            }
        }
        if (total > samplePolicy.maxTotalValues()) {
            mismatches.add(
                    "样例值总数超过预算：total=" + total
                            + ", max=" + samplePolicy.maxTotalValues());
        }
    }

    private static int officialColumnCount(BirdSchemaDescription official) {
        return official.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum();
    }

    private static int officialForeignKeyCount(BirdSchemaDescription official) {
        return official.tables().values().stream()
                .mapToInt(table -> table.foreignKeys().size())
                .sum();
    }

    private static int officialDescribedFieldCount(
            BirdSchemaDescription official) {
        return (int) official.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !field.description().isBlank())
                .count();
    }

    private static Set<Mschema.FkDef> officialForeignKeys(
            BirdSchemaDescription official) {
        return official.tables().values().stream()
                .flatMap(table -> table.foreignKeys().stream())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static int columnCount(Mschema schema) {
        return schema.tables().values().stream()
                .mapToInt(table -> table.fields().size())
                .sum();
    }

    private static int describedFieldCount(Mschema schema) {
        return (int) schema.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .filter(field -> !safe(field.comment()).isBlank())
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

    private static Map<String, Long> typeDistribution(Mschema schema) {
        Map<String, Long> distribution = new TreeMap<>();
        schema.tables().values().stream()
                .flatMap(table -> table.fields().values().stream())
                .forEach(field -> distribution.merge(
                        normalizeType(field.type()), 1L, Long::sum));
        return Collections.unmodifiableMap(distribution);
    }

    private static boolean containsForbiddenSampleCharacter(String value) {
        return value.codePoints().anyMatch(codePoint -> {
            int type = Character.getType(codePoint);
            return Character.isISOControl(codePoint)
                    || type == Character.FORMAT
                    || type == Character.LINE_SEPARATOR
                    || type == Character.PARAGRAPH_SEPARATOR;
        });
    }

    private static String normalizeType(String type) {
        return type == null
                ? ""
                : type.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }

    private static String safe(String value) {
        return value == null ? "" : value.trim();
    }

    public record PrecheckResult(
            String contractVersion,
            boolean ok,
            String subsetPath,
            long subsetSizeBytes,
            String subsetSha256,
            int subsetRowCount,
            Map<String, Integer> subsetCountsByDb,
            List<TargetCheck> targets,
            List<String> mismatches) {

        public PrecheckResult {
            contractVersion = requireText(contractVersion, "contractVersion");
            subsetPath = requireText(subsetPath, "subsetPath");
            if (subsetSizeBytes <= 0) {
                throw new IllegalArgumentException("subsetSizeBytes 必须大于 0");
            }
            subsetSha256 = requireSha256(subsetSha256);
            if (subsetRowCount != EXPECTED_SUBSET_ROWS) {
                throw new IllegalArgumentException(
                        "subsetRowCount 必须为 " + EXPECTED_SUBSET_ROWS);
            }
            subsetCountsByDb = Collections.unmodifiableMap(
                    new TreeMap<>(Objects.requireNonNull(
                            subsetCountsByDb, "subsetCountsByDb 不能为空")));
            targets = List.copyOf(
                    Objects.requireNonNull(targets, "targets 不能为空"));
            mismatches = List.copyOf(
                    Objects.requireNonNull(mismatches, "mismatches 不能为空"));
            if (ok != mismatches.isEmpty()) {
                throw new IllegalArgumentException(
                        "PrecheckResult.ok 与 mismatches 不一致");
            }
        }
    }

    public record TargetCheck(
            String targetId,
            String dbId,
            String engineVersion,
            String artifactPolicy,
            String schemaHash,
            int tableCount,
            int columnCount,
            int foreignKeyCount,
            int describedFieldCount,
            int officialTableCount,
            int officialColumnCount,
            int officialForeignKeyCount,
            int officialDescribedFieldCount,
            int fieldsWithExamples,
            int exampleValueCount,
            Map<String, Long> typeDistribution,
            List<String> mismatches) {

        public TargetCheck {
            targetId = requireText(targetId, "targetId");
            dbId = requireText(dbId, "dbId");
            engineVersion = requireText(engineVersion, "engineVersion");
            artifactPolicy = requireText(artifactPolicy, "artifactPolicy");
            schemaHash = requireSha256(schemaHash);
            if (tableCount < 0 || columnCount < 0 || foreignKeyCount < 0
                    || describedFieldCount < 0 || officialTableCount < 0
                    || officialColumnCount < 0
                    || officialForeignKeyCount < 0
                    || officialDescribedFieldCount < 0
                    || fieldsWithExamples < 0 || exampleValueCount < 0) {
                throw new IllegalArgumentException("目标检查计数不能为负数");
            }
            typeDistribution = Collections.unmodifiableMap(
                    new TreeMap<>(Objects.requireNonNull(
                            typeDistribution, "typeDistribution 不能为空")));
            mismatches = List.copyOf(
                    Objects.requireNonNull(mismatches, "mismatches 不能为空"));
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
        String text = requireText(value, "sha256").toLowerCase(Locale.ROOT);
        if (!text.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException(
                    "sha256 必须是 64 位十六进制");
        }
        return text;
    }
}
