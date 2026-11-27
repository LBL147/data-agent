package com.pangruixin.llm.mentor.agentx.eval.targets;

import java.util.List;
import java.util.Map;

/**
 * Allow-list registry for benchmark targets.
 *
 * <p>Step 2.2e intentionally exposes exactly one target. Later steps can add
 * more targets, but unknown IDs and management-database URLs must fail before
 * a connection is attempted.</p>
 */
public final class EvaluationTargetRegistry {

    public static final String FORMULA_1_TARGET_ID = "bird-mini-dev/formula_1";

    private static final String FORMULA_1_DB_ID = "formula_1";
    private static final String LOCAL_HOST = "127.0.0.1";
    private static final int LOCAL_PORT = 13307;
    private static final String READ_ONLY_USER = "bird_ro";

    private final Map<String, EvaluationTarget> targets;

    private EvaluationTargetRegistry(Map<String, EvaluationTarget> targets) {
        this.targets = Map.copyOf(targets);
    }

    public static EvaluationTargetRegistry fromEnvironment() {
        String targetId = requireEnv("BIRD_EVAL_TARGET_ID");
        if (!FORMULA_1_TARGET_ID.equals(targetId)) {
            throw new IllegalArgumentException("未知的评测目标：" + targetId);
        }

        EvaluationTarget target = new EvaluationTarget(
                FORMULA_1_TARGET_ID,
                FORMULA_1_DB_ID,
                requireEnv("BIRD_EVAL_JDBC_URL"),
                requireEnv("BIRD_EVAL_DB_USER"),
                requireEnv("BIRD_EVAL_DB_PASSWORD_FILE"),
                FORMULA_1_DB_ID,
                LOCAL_HOST,
                LOCAL_PORT);

        if (!READ_ONLY_USER.equals(target.username())) {
            throw new IllegalArgumentException("评测目标必须使用只读账号 " + READ_ONLY_USER);
        }
        return new EvaluationTargetRegistry(Map.of(targetId, target));
    }

    public EvaluationTarget require(String targetId) {
        if (targetId == null || targetId.isBlank()) {
            throw new IllegalArgumentException("targetId 不能为空");
        }
        EvaluationTarget target = targets.get(targetId.trim());
        if (target == null) {
            throw new IllegalArgumentException("未知的评测目标：" + targetId);
        }
        return target;
    }

    public List<String> knownTargetIds() {
        return targets.keySet().stream().sorted().toList();
    }

    private static String requireEnv(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("缺少环境变量：" + name);
        }
        return value.trim();
    }
}
