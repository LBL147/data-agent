package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Composite cache identity for one prompt-visible schema snapshot.
 */
public record EvaluationSchemaCacheKey(
        String targetId,
        String dbId,
        String catalogId,
        String dataRevision,
        String engineVersion,
        String schemaHash,
        String artifactPolicy) {

    private static final Pattern SHA_256 = Pattern.compile("[0-9a-f]{64}");
    private static final Pattern POLICY = Pattern.compile("[A-Za-z0-9._-]+");

    public EvaluationSchemaCacheKey {
        targetId = requireText(targetId, "targetId");
        dbId = requireText(dbId, "dbId");
        catalogId = requireText(catalogId, "catalogId");
        dataRevision = requireText(dataRevision, "dataRevision");
        engineVersion = requireText(engineVersion, "engineVersion");
        schemaHash = requireText(schemaHash, "schemaHash").toLowerCase(Locale.ROOT);
        artifactPolicy = requireText(artifactPolicy, "artifactPolicy");

        if (!SHA_256.matcher(schemaHash).matches()) {
            throw new IllegalArgumentException("schemaHash 必须是 64 位十六进制 SHA-256");
        }
        if (!POLICY.matcher(artifactPolicy).matches()) {
            throw new IllegalArgumentException("artifactPolicy 含有非法字符");
        }
    }

    public static EvaluationSchemaCacheKey of(
            EvaluationExecutionContext context,
            String schemaHash,
            String artifactPolicy) {
        Objects.requireNonNull(context, "context 不能为空");
        var schema = context.target().schema();
        return new EvaluationSchemaCacheKey(
                context.targetId(),
                context.dbId(),
                schema.catalogId(),
                schema.dataRevision(),
                schema.engineVersion(),
                schemaHash,
                artifactPolicy);
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return trimmed;
    }
}
