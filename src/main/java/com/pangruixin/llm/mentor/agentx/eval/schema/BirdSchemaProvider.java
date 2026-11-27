package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.service.MschemaFormatter;
import com.pangruixin.llm.mentor.agentx.service.SchemaProvider;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Prompt-facing schema provider bound to exactly one evaluation snapshot.
 *
 * <p>It is deliberately not a Spring bean. The trusted evaluation runner must
 * construct it with the already-resolved target snapshot.</p>
 */
public final class BirdSchemaProvider implements SchemaProvider {

    private final EvaluationSchemaSnapshot snapshot;

    public BirdSchemaProvider(EvaluationSchemaSnapshot snapshot) {
        this.snapshot = Objects.requireNonNull(snapshot, "snapshot 不能为空");
    }

    @Override
    public String listTables() {
        Mschema schema = snapshot.schema();
        if (schema.tables().isEmpty()) {
            return "schema 为空——目标 Schema 快照没有可展示的表。";
        }
        return MschemaFormatter.formatTableList(schema);
    }

    @Override
    public String describeTables(List<String> tableNames) {
        if (tableNames == null || tableNames.isEmpty()) {
            return "tableNames 为空。请传入具体表名，或先调 listTables 查看可用的表。";
        }

        Mschema schema = snapshot.schema();
        List<String> found = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String name : normalizeNames(tableNames)) {
            if (schema.tables().containsKey(name)) {
                found.add(name);
            } else {
                missing.add(name);
            }
        }

        if (found.isEmpty()) {
            return "未找到匹配的表：" + String.join(", ", missing)
                    + "。请确认表名拼写（建议先调 listTables 看准确表名）。";
        }

        StringBuilder output = new StringBuilder(
                MschemaFormatter.formatTables(schema, found));
        if (!missing.isEmpty()) {
            output.append("\n\n⚠ 未找到的表：").append(String.join(", ", missing))
                    .append("（已跳过；建议调 listTables 核对准确表名）");
        }
        return output.toString().trim();
    }

    public EvaluationSchemaSnapshot snapshot() {
        return snapshot;
    }

    private static List<String> normalizeNames(List<String> tableNames) {
        List<String> names = tableNames;
        if (tableNames.size() == 1 && tableNames.get(0) != null
                && tableNames.get(0).contains(",")) {
            names = Arrays.stream(tableNames.get(0).split(","))
                    .map(String::trim)
                    .filter(name -> !name.isEmpty())
                    .collect(Collectors.toList());
        }
        return names.stream()
                .map(name -> name == null ? "" : name.trim())
                .filter(name -> !name.isEmpty())
                .toList();
    }
}
