package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Converts physical database names into the canonical names visible to the model.
 */
final class EvaluationSchemaMapper {

    private EvaluationSchemaMapper() {
    }

    static Mschema toCanonical(EvaluationExecutionContext context, Mschema physical) {
        Objects.requireNonNull(context, "context 不能为空");
        Objects.requireNonNull(physical, "physical 不能为空");

        if (!context.dbId().equals(physical.dbId())) {
            throw new IllegalStateException(
                    "目标 Schema 数据库不一致：expected=" + context.dbId()
                            + ", actual=" + physical.dbId());
        }

        Map<String, String> mapping = context.target().schema().tableMappings();
        Set<String> expectedPhysical = mapping.keySet();
        if (!expectedPhysical.equals(physical.tables().keySet())) {
            throw new IllegalStateException("目标 Schema 表集合不一致，无法规范化");
        }

        Map<String, Mschema.TableDef> canonicalTables = new TreeMap<>();
        for (Map.Entry<String, Mschema.TableDef> entry : physical.tables().entrySet()) {
            String canonicalName = mapping.get(entry.getKey());
            if (canonicalName == null) {
                throw new IllegalStateException("物理表缺少规范名映射：" + entry.getKey());
            }

            Map<String, Mschema.FieldDef> fields = new TreeMap<>(entry.getValue().fields());
            Mschema.TableDef canonicalTable = new Mschema.TableDef(
                    entry.getValue().comment(),
                    Collections.unmodifiableMap(new LinkedHashMap<>(fields)));
            if (canonicalTables.put(canonicalName, canonicalTable) != null) {
                throw new IllegalStateException("规范表名重复：" + canonicalName);
            }
        }

        List<Mschema.FkDef> canonicalForeignKeys = new ArrayList<>();
        for (Mschema.FkDef fk : physical.foreignKeys()) {
            String table = requireMapped(mapping, fk.table());
            String refTable = requireMapped(mapping, fk.refTable());
            canonicalForeignKeys.add(new Mschema.FkDef(
                    table, fk.column(), refTable, fk.refColumn()));
        }
        canonicalForeignKeys.sort(
                Comparator.comparing(Mschema.FkDef::table)
                        .thenComparing(Mschema.FkDef::column)
                        .thenComparing(Mschema.FkDef::refTable)
                        .thenComparing(Mschema.FkDef::refColumn));

        return new Mschema(
                context.dbId(),
                Collections.unmodifiableMap(canonicalTables),
                List.copyOf(canonicalForeignKeys));
    }

    private static String requireMapped(Map<String, String> mapping, String physicalName) {
        String canonicalName = mapping.get(physicalName);
        if (canonicalName == null) {
            throw new IllegalStateException("外键引用了未注册的物理表：" + physicalName);
        }
        return canonicalName;
    }
}
