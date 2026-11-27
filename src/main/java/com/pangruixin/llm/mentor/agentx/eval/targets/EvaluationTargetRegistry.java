package com.pangruixin.llm.mentor.agentx.eval.targets;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Allow-list registry for benchmark targets.
 *
 * <p>Step 3 makes the target identity explicit: target_id and db_id are both
 * indexed, every target owns a schema reference and table mapping, and unknown,
 * duplicate or management-database entries fail before a connection is
 * attempted.</p>
 */
public final class EvaluationTargetRegistry {

    public static final String FORMULA_1_TARGET_ID = "bird-mini-dev/formula_1";
    public static final String FORMULA_1_DB_ID = "formula_1";
    public static final String FORMULA_1_CONNECTION_PROFILE_ID = "bird-mini-dev/local-mysql-13307";
    public static final String FORMULA_1_CATALOG_ID = "bird-mini-dev";
    public static final String FORMULA_1_DATA_REVISION = "minidev1024-20261026";
    public static final String FORMULA_1_ENGINE_VERSION = "mysql-8.4.0";

    private static final String LOCAL_HOST = "127.0.0.1";
    private static final int LOCAL_PORT = 13307;
    private static final int MANAGEMENT_PORT = 13306;
    private static final String READ_ONLY_USER = "bird_ro";
    private static final String MANAGEMENT_DB = "dodo_agentx";

    private static final List<String> FORMULA_1_TABLES = List.of(
            "circuits",
            "constructorResults",
            "constructorStandings",
            "constructors",
            "driverStandings",
            "drivers",
            "lapTimes",
            "pitStops",
            "qualifying",
            "races",
            "results",
            "seasons",
            "status");

    private final Map<String, EvaluationTarget> byTargetId;
    private final Map<String, EvaluationTarget> byDbId;

    private EvaluationTargetRegistry(List<EvaluationTarget> targets) {
        Objects.requireNonNull(targets, "targets 不能为空");
        if (targets.isEmpty()) {
            throw new IllegalArgumentException("注册表至少需要一个评测目标");
        }

        Map<String, EvaluationTarget> targetIndex = new LinkedHashMap<>();
        Map<String, EvaluationTarget> dbIndex = new LinkedHashMap<>();
        Set<String> schemaKeys = new HashSet<>();

        for (EvaluationTarget target : targets) {
            Objects.requireNonNull(target, "target 不能为空");
            validateTarget(target);

            EvaluationTarget previous = targetIndex.putIfAbsent(target.targetId(), target);
            if (previous != null) {
                throw new IllegalArgumentException("重复的 targetId：" + target.targetId());
            }
            previous = dbIndex.putIfAbsent(target.dbId(), target);
            if (previous != null) {
                throw new IllegalArgumentException("重复的 dbId：" + target.dbId());
            }
            if (!schemaKeys.add(target.schema().cacheKey())) {
                throw new IllegalArgumentException("重复的 Schema cacheKey：" + target.schema().cacheKey());
            }
        }

        this.byTargetId = Map.copyOf(targetIndex);
        this.byDbId = Map.copyOf(dbIndex);
    }

    public static EvaluationTargetRegistry fromEnvironment() {
        String targetId = requireEnv("BIRD_EVAL_TARGET_ID");
        if (!FORMULA_1_TARGET_ID.equals(targetId)) {
            throw new IllegalArgumentException("未知的评测目标：" + targetId);
        }

        EvaluationTarget target = new EvaluationTarget(
                FORMULA_1_TARGET_ID,
                FORMULA_1_DB_ID,
                FORMULA_1_CONNECTION_PROFILE_ID,
                requireEnv("BIRD_EVAL_JDBC_URL"),
                requireEnv("BIRD_EVAL_DB_USER"),
                requireEnv("BIRD_EVAL_DB_PASSWORD_FILE"),
                FORMULA_1_DB_ID,
                LOCAL_HOST,
                LOCAL_PORT,
                formula1Schema());

        if (!READ_ONLY_USER.equals(target.username())) {
            throw new IllegalArgumentException("评测目标必须使用只读账号 " + READ_ONLY_USER);
        }
        return of(List.of(target));
    }

    static EvaluationTargetRegistry of(List<EvaluationTarget> targets) {
        return new EvaluationTargetRegistry(targets);
    }

    static EvaluationSchemaRef formula1Schema() {
        Map<String, String> tableMappings = new LinkedHashMap<>();
        FORMULA_1_TABLES.forEach(table -> tableMappings.put(table, table));
        return new EvaluationSchemaRef(
                FORMULA_1_CATALOG_ID,
                FORMULA_1_DB_ID,
                FORMULA_1_DATA_REVISION,
                FORMULA_1_ENGINE_VERSION,
                tableMappings);
    }

    public EvaluationTarget requireByTargetId(String targetId) {
        return requireFrom(byTargetId, targetId, "targetId");
    }

    public EvaluationTarget requireByDbId(String dbId) {
        return requireFrom(byDbId, dbId, "dbId");
    }

    /**
     * Backward-compatible alias used by the Step 2.2e smoke test.
     */
    public EvaluationTarget require(String targetId) {
        return requireByTargetId(targetId);
    }

    public List<String> knownTargetIds() {
        return byTargetId.keySet().stream().sorted().toList();
    }

    public List<String> knownDbIds() {
        return byDbId.keySet().stream().sorted().toList();
    }

    private static EvaluationTarget requireFrom(
            Map<String, EvaluationTarget> index, String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        EvaluationTarget target = index.get(value.trim());
        if (target == null) {
            throw new IllegalArgumentException("未知的评测目标 " + field + "：" + value);
        }
        return target;
    }

    private static void validateTarget(EvaluationTarget target) {
        if (!READ_ONLY_USER.equals(target.username())) {
            throw new IllegalArgumentException("评测目标必须使用只读账号 " + READ_ONLY_USER);
        }
        if (target.expectedPort() == MANAGEMENT_PORT) {
            throw new IllegalArgumentException("评测目标不得使用管理库端口 " + MANAGEMENT_PORT);
        }
        if (MANAGEMENT_DB.equalsIgnoreCase(target.dbId())) {
            throw new IllegalArgumentException("评测目标不得使用管理库 " + MANAGEMENT_DB);
        }
        String jdbcUrl = target.jdbcUrl().toLowerCase(Locale.ROOT);
        if (jdbcUrl.contains("/" + MANAGEMENT_DB)) {
            throw new IllegalArgumentException("评测目标 JDBC URL 不得指向管理库 " + MANAGEMENT_DB);
        }
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("缺少环境变量：" + name);
        }
        return value.trim();
    }
}
