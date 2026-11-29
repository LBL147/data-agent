package com.pangruixin.llm.mentor.agentx.eval.config;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.pangruixin.llm.mentor.agentx.eval.prompt.BirdPromptBuilder;
import com.pangruixin.llm.mentor.agentx.eval.schema.EvaluationSchemaSnapshot;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Strict loader for the draft benchmark-bird configuration.
 *
 * <p>Parsing rejects unknown keys, credentials and unsafe business-mode
 * leakage. This class is deliberately not a Spring bean and does not connect
 * to any database.</p>
 */
public final class BenchmarkBirdConfigLoader {

    public static final String CONFIG_VERSION = "benchmark-bird-v1";
    public static final String PROFILE = "benchmark-bird";
    public static final String DRAFT_STATUS = "DRAFT_PENDING_STEP8";

    private static final Set<String> ALLOWED_TOOLS = Set.of(
            "listTables", "describeTables", "validateSql", "executeSql");

    private static final Set<String> REQUIRED_FORBIDDEN_TOOLS = Set.of(
            "SkillsTool", "tool_search", "Tavily", "FileSystem", "Grep", "Bash",
            "AnalyzeFile", "chart", "TimeTool", "LookupGlossary", "calculate");

    private static final Set<String> REQUIRED_DB_IDS = Set.of(
            EvaluationTargetRegistry.FORMULA_1_DB_ID,
            EvaluationTargetRegistry.STUDENT_CLUB_DB_ID);

    private static final List<String> SENSITIVE_MARKERS = List.of(
            "password", "jdbc:", "api-key", "apikey", "sk-", "bearer ",
            "authorization:", "secret");

    private static final ObjectMapper YAML = new ObjectMapper(new YAMLFactory())
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);

    public BenchmarkBirdConfig load(Path path) {
        Objects.requireNonNull(path, "path 不能为空");
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8), path.toString());
        } catch (IOException e) {
            throw new IllegalArgumentException("读取 benchmark-bird 配置失败：" + path, e);
        }
    }

    public BenchmarkBirdConfig parse(String yaml) {
        return parse(yaml, "<memory>");
    }

    private BenchmarkBirdConfig parse(String yaml, String source) {
        if (yaml == null || yaml.isBlank()) {
            throw new IllegalArgumentException("benchmark-bird 配置为空：" + source);
        }
        rejectSensitiveText(yaml, source);

        BenchmarkBirdConfig config;
        try {
            config = YAML.readValue(yaml, BenchmarkBirdConfig.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "解析 benchmark-bird 配置失败（" + source + "）："
                            + e.getOriginalMessage(), e);
        }
        validate(config);
        return config;
    }

    private static void rejectSensitiveText(String yaml, String source) {
        String lower = yaml.toLowerCase(Locale.ROOT);
        for (String marker : SENSITIVE_MARKERS) {
            if (lower.contains(marker)) {
                throw new IllegalArgumentException(
                        "benchmark-bird 配置包含敏感字段或连接信息，禁止写入凭据："
                                + marker + "（" + source + "）");
            }
        }
    }

    private static void validate(BenchmarkBirdConfig config) {
        requireEquals(config.configVersion(), "config_version", CONFIG_VERSION);
        requireEquals(config.profile(), "profile", PROFILE);
        requireEquals(config.status(), "status", DRAFT_STATUS);

        validateTargets(config.targets());
        validatePrompt(require(config.prompt(), "prompt"));
        validateTools(require(config.tools(), "tools"));
        validateSqlPolicy(require(config.sqlPolicy(), "sql_policy"));
        validateEvidence(require(config.evidence(), "evidence"));

        List<String> pending = requireList(
                config.pendingVerification(), "pending_verification");
        if (pending.size() < 3) {
            throw new IllegalArgumentException("pending_verification 至少需要 3 条待核实项");
        }
    }

    private static void validateTargets(List<BenchmarkBirdConfig.Target> targets) {
        if (targets == null || targets.isEmpty()) {
            throw new IllegalArgumentException("targets 不能为空");
        }
        if (targets.size() != REQUIRED_DB_IDS.size()) {
            throw new IllegalArgumentException(
                    "targets 必须恰好声明 " + REQUIRED_DB_IDS.size() + " 个目标");
        }

        Set<String> targetIds = new LinkedHashSet<>();
        Set<String> dbIds = new LinkedHashSet<>();
        for (BenchmarkBirdConfig.Target target : targets) {
            target = require(target, "targets 项");
            if (target.targetId() == null || target.targetId().isBlank()) {
                throw new IllegalArgumentException("targets.target_id 不能为空");
            }
            if (target.dbId() == null || target.dbId().isBlank()) {
                throw new IllegalArgumentException("targets.db_id 不能为空");
            }
            if (!targetIds.add(target.targetId())) {
                throw new IllegalArgumentException(
                        "targets 包含重复 target_id：" + target.targetId());
            }
            if (!dbIds.add(target.dbId())) {
                throw new IllegalArgumentException(
                        "targets 包含重复 db_id：" + target.dbId());
            }
            validateTarget(target);
        }
        if (!dbIds.equals(REQUIRED_DB_IDS)) {
            throw new IllegalArgumentException(
                    "targets db_id 必须严格为 " + REQUIRED_DB_IDS + "，实际为 " + dbIds);
        }
    }

    private static void validateTarget(BenchmarkBirdConfig.Target target) {
        String expectedTargetId = switch (target.dbId()) {
            case EvaluationTargetRegistry.FORMULA_1_DB_ID ->
                    EvaluationTargetRegistry.FORMULA_1_TARGET_ID;
            case EvaluationTargetRegistry.STUDENT_CLUB_DB_ID ->
                    EvaluationTargetRegistry.STUDENT_CLUB_TARGET_ID;
            default -> throw new IllegalArgumentException(
                    "未知的 target.db_id：" + target.dbId());
        };
        requireEquals(target.targetId(), "target.target_id", expectedTargetId);
        requireEquals(target.schemaPolicy(), "target.schema_policy",
                EvaluationSchemaSnapshot
                        .METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1);
        requireEquals(target.promptContract(), "target.prompt_contract",
                BirdPromptBuilder.CONTRACT_VERSION);
    }

    private static void validatePrompt(BenchmarkBirdConfig.Prompt prompt) {
        requireEquals(prompt.identity(), "prompt.identity",
                "bird-mini-dev-text-to-sql");
        requireEquals(prompt.officialEvidence(), "prompt.official_evidence",
                "allowed");
        requireEquals(prompt.businessGlossary(), "prompt.business_glossary",
                "forbidden");
        requireEquals(prompt.currentTime(), "prompt.current_time",
                "forbidden");
        requireEquals(prompt.skills(), "prompt.skills", "forbidden");
        requireEquals(prompt.sessionFiles(), "prompt.session_files",
                "forbidden");
        requireInt(prompt.maxPromptCodePoints(),
                "prompt.max_prompt_code_points",
                BirdPromptBuilder.MAX_PROMPT_CODE_POINTS);
    }

    private static void validateTools(BenchmarkBirdConfig.Tools tools) {
        List<String> allowed = requireList(tools.allowed(), "tools.allowed");
        List<String> forbidden = requireList(tools.forbidden(), "tools.forbidden");

        Set<String> allowedSet = new LinkedHashSet<>(allowed);
        if (allowedSet.size() != allowed.size()) {
            throw new IllegalArgumentException("tools.allowed 不能包含重复项");
        }
        if (!allowedSet.equals(ALLOWED_TOOLS)) {
            throw new IllegalArgumentException(
                    "tools.allowed 必须严格等于 " + ALLOWED_TOOLS
                            + "，实际为 " + allowedSet);
        }

        Set<String> forbiddenSet = new LinkedHashSet<>(forbidden);
        if (forbiddenSet.size() != forbidden.size()) {
            throw new IllegalArgumentException("tools.forbidden 不能包含重复项");
        }
        if (!forbiddenSet.containsAll(REQUIRED_FORBIDDEN_TOOLS)) {
            Set<String> missing = new LinkedHashSet<>(REQUIRED_FORBIDDEN_TOOLS);
            missing.removeAll(forbiddenSet);
            throw new IllegalArgumentException("tools.forbidden 缺少业务工具：" + missing);
        }
        for (String tool : allowedSet) {
            if (forbiddenSet.stream().anyMatch(item -> item.equalsIgnoreCase(tool))) {
                throw new IllegalArgumentException(
                        "tools.allowed 与 tools.forbidden 冲突：" + tool);
            }
        }
        if (!Boolean.FALSE.equals(tools.deferredToolSearch())) {
            throw new IllegalArgumentException("tools.deferred_tool_search 必须为 false");
        }
    }

    private static void validateSqlPolicy(BenchmarkBirdConfig.SqlPolicy sqlPolicy) {
        requireTrue(sqlPolicy.readOnly(), "sql_policy.read_only");
        requireFalse(sqlPolicy.allowMultiStatement(),
                "sql_policy.allow_multi_statement");
        requireTrue(sqlPolicy.dangerousStatementProtection(),
                "sql_policy.dangerous_statement_protection");

        BenchmarkBirdConfig.MaxJoins maxJoins = require(
                sqlPolicy.maxJoins(), "sql_policy.max_joins");
        requireInt(maxJoins.businessDefault(),
                "sql_policy.max_joins.business_default", 3);
        requireInt(maxJoins.benchmarkEffective(),
                "sql_policy.max_joins.benchmark_effective", 3);
        requireEquals(maxJoins.verificationStatus(),
                "sql_policy.max_joins.verification_status", "PENDING_STEP8");

        BenchmarkBirdConfig.Limit limit = require(
                sqlPolicy.limit(), "sql_policy.limit");
        requireInt(limit.probeMaxRows(),
                "sql_policy.limit.probe_max_rows", 200);
        requireFalse(limit.finalSqlAutoLimit(),
                "sql_policy.limit.final_sql_auto_limit");
        requireEquals(limit.verificationStatus(),
                "sql_policy.limit.verification_status", "PENDING_S3");

        BenchmarkBirdConfig.ExplainPrecheck explain = require(
                sqlPolicy.explainPrecheck(), "sql_policy.explain_precheck");
        requireEquals(explain.mode(),
                "sql_policy.explain_precheck.mode", "business_block");
        requireFalse(explain.silentRewrite(),
                "sql_policy.explain_precheck.silent_rewrite");
        requireEquals(explain.verificationStatus(),
                "sql_policy.explain_precheck.verification_status", "PENDING_STEP8");
    }

    private static void validateEvidence(BenchmarkBirdConfig.Evidence evidence) {
        requireTrue(evidence.officialEvidenceAllowed(),
                "evidence.official_evidence_allowed");
        requireFalse(evidence.goldSqlAllowed(), "evidence.gold_sql_allowed");
    }

    private static <T> T require(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        return value;
    }

    private static List<String> requireList(List<String> value, String field) {
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        for (String item : value) {
            if (item == null || item.isBlank()) {
                throw new IllegalArgumentException(field + " 不能包含空白项");
            }
        }
        return value;
    }

    private static void requireEquals(String actual, String field, String expected) {
        if (!expected.equals(actual)) {
            throw new IllegalArgumentException(
                    field + " 必须为 " + expected + "，实际为 " + actual);
        }
    }

    private static void requireInt(Integer actual, String field, int expected) {
        if (actual == null || actual != expected) {
            throw new IllegalArgumentException(
                    field + " 必须为 " + expected + "，实际为 " + actual);
        }
    }

    private static void requireTrue(Boolean actual, String field) {
        if (!Boolean.TRUE.equals(actual)) {
            throw new IllegalArgumentException(field + " 必须为 true");
        }
    }

    private static void requireFalse(Boolean actual, String field) {
        if (!Boolean.FALSE.equals(actual)) {
            throw new IllegalArgumentException(field + " 必须为 false");
        }
    }
}
