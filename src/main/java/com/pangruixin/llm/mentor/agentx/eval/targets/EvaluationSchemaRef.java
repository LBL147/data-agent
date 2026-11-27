package com.pangruixin.llm.mentor.agentx.eval.targets;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Immutable schema identity and table mapping for one benchmark target.
 *
 * <p>The cache key deliberately includes the catalog, database, data revision and
 * engine version. A later step may append a schema hash, but it must never be
 * shared across different db_id values.</p>
 */
public record EvaluationSchemaRef(
        String catalogId,
        String schemaName,
        String dataRevision,
        String engineVersion,
        Map<String, String> tableMappings) {

    private static final Pattern SAFE_TABLE_NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    public EvaluationSchemaRef {
        catalogId = requireText(catalogId, "catalogId");
        schemaName = requireText(schemaName, "schemaName");
        dataRevision = requireText(dataRevision, "dataRevision");
        engineVersion = requireText(engineVersion, "engineVersion");

        Objects.requireNonNull(tableMappings, "tableMappings 不能为空");
        if (tableMappings.isEmpty()) {
            throw new IllegalArgumentException("tableMappings 不能为空");
        }

        Map<String, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : tableMappings.entrySet()) {
            String physical = requireTableName(entry.getKey(), "physicalTable");
            String canonical = requireTableName(entry.getValue(), "canonicalTable");
            if (normalized.put(physical, canonical) != null) {
                throw new IllegalArgumentException("重复的物理表名：" + physical);
            }
        }
        if (new HashSet<>(normalized.values()).size() != normalized.size()) {
            throw new IllegalArgumentException("canonicalTable 不能重复映射到同一个名称");
        }
        tableMappings = Collections.unmodifiableMap(normalized);
    }

    /**
     * Stable key for Schema snapshots and caches; it must differ per db_id.
     */
    public String cacheKey() {
        return catalogId + "/" + schemaName + "/" + dataRevision + "/" + engineVersion;
    }

    public Set<String> physicalTableNames() {
        return tableMappings.keySet();
    }

    public Set<String> canonicalTableNames() {
        return Set.copyOf(tableMappings.values());
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return trimmed;
    }

    private static String requireTableName(String value, String field) {
        String trimmed = requireText(value, field);
        if (!SAFE_TABLE_NAME.matcher(trimmed).matches()) {
            throw new IllegalArgumentException(field + " 不是安全的 SQL 标识符：" + trimmed);
        }
        return trimmed;
    }
}
