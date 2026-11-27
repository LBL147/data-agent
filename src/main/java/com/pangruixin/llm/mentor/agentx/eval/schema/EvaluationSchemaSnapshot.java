package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Immutable, hash-addressed schema snapshot for one trusted evaluation target.
 */
public record EvaluationSchemaSnapshot(
        EvaluationExecutionContext context,
        Mschema schema,
        String schemaHash,
        String artifactPolicy) {

    public static final String METADATA_ONLY_V1 = "metadata-only-v1";
    public static final String METADATA_PLUS_OFFICIAL_DESCRIPTIONS_V1 =
            "metadata-plus-official-descriptions-v1";
    public static final String METADATA_PLUS_OFFICIAL_DESCRIPTIONS_AND_TARGET_SAMPLES_V1 =
            "metadata-plus-official-descriptions-and-target-samples-v1";

    public EvaluationSchemaSnapshot {
        Objects.requireNonNull(context, "context 不能为空");
        Objects.requireNonNull(schema, "schema 不能为空");
        Objects.requireNonNull(schemaHash, "schemaHash 不能为空");
        Objects.requireNonNull(artifactPolicy, "artifactPolicy 不能为空");
        artifactPolicy = artifactPolicy.trim();

        if (!context.dbId().equals(schema.dbId())) {
            throw new IllegalArgumentException("schema.dbId 与 context.dbId 不一致");
        }
        Set<String> expectedTables = context.target().schema().canonicalTableNames();
        if (!expectedTables.equals(schema.tables().keySet())) {
            throw new IllegalArgumentException("schema 表集合与目标注册表不一致");
        }

        Set<String> knownTables = new HashSet<>(schema.tables().keySet());
        for (Mschema.FkDef fk : schema.foreignKeys()) {
            if (!knownTables.contains(fk.table()) || !knownTables.contains(fk.refTable())) {
                throw new IllegalArgumentException("schema 外键引用了未注册的表");
            }
        }

        String actualHash = EvaluationSchemaHasher.hash(schema);
        if (!actualHash.equals(schemaHash)) {
            throw new IllegalArgumentException("schemaHash 与 Schema 内容不一致");
        }
        if (artifactPolicy.isBlank()) {
            throw new IllegalArgumentException("artifactPolicy 不能为空白");
        }
    }

    public static EvaluationSchemaSnapshot of(
            EvaluationExecutionContext context,
            Mschema schema,
            String artifactPolicy) {
        return new EvaluationSchemaSnapshot(
                context,
                schema,
                EvaluationSchemaHasher.hash(schema),
                artifactPolicy);
    }

    public EvaluationSchemaCacheKey cacheKey() {
        return EvaluationSchemaCacheKey.of(context, schemaHash, artifactPolicy);
    }
}
