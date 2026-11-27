package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationExecutionContext;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Applies official field descriptions to a canonical target schema while
 * preserving the base schema facts.
 */
final class EvaluationSchemaDescriptionOverlay {

    private EvaluationSchemaDescriptionOverlay() {
    }

    static Mschema apply(
            EvaluationExecutionContext context,
            Mschema physical,
            BirdSchemaDescription descriptions) {
        Objects.requireNonNull(context, "context 不能为空");
        Objects.requireNonNull(physical, "physical 不能为空");
        Objects.requireNonNull(descriptions, "descriptions 不能为空");

        if (!context.dbId().equals(physical.dbId())) {
            throw new IllegalStateException(
                    "物理 Schema db_id 与目标不一致：expected=" + context.dbId()
                            + ", actual=" + physical.dbId());
        }
        if (!context.dbId().equals(descriptions.dbId())) {
            throw new IllegalStateException(
                    "官方描述 db_id 与目标不一致：expected=" + context.dbId()
                            + ", actual=" + descriptions.dbId());
        }
        requireSameSet(
                "表集合",
                physical.tables().keySet(),
                descriptions.tables().keySet());

        Map<String, Mschema.TableDef> mergedTables = new LinkedHashMap<>();
        for (Map.Entry<String, Mschema.TableDef> entry : physical.tables().entrySet()) {
            String tableName = entry.getKey();
            Mschema.TableDef physicalTable = entry.getValue();
            BirdSchemaDescription.Table description = descriptions.tables().get(tableName);
            requireSameSet(
                    "表 " + tableName + " 的字段集合",
                    physicalTable.fields().keySet(),
                    description.fields().keySet());

            Set<String> physicalPrimaryKey = new LinkedHashSet<>();
            physicalTable.fields().forEach((name, field) -> {
                if (field.primaryKey()) {
                    physicalPrimaryKey.add(name);
                }
            });
            requireSameSet(
                    "表 " + tableName + " 的主键集合",
                    physicalPrimaryKey,
                    description.primaryKey());

            Set<Mschema.FkDef> physicalForeignKeys = new LinkedHashSet<>();
            for (Mschema.FkDef foreignKey : physical.foreignKeys()) {
                if (tableName.equals(foreignKey.table())) {
                    physicalForeignKeys.add(foreignKey);
                }
            }
            requireSameSet(
                    "表 " + tableName + " 的外键集合",
                    physicalForeignKeys,
                    Set.copyOf(description.foreignKeys()));

            Map<String, Mschema.FieldDef> mergedFields = new LinkedHashMap<>();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : physicalTable.fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                Mschema.FieldDef physicalField = fieldEntry.getValue();
                BirdSchemaDescription.Field described =
                        description.fields().get(fieldName);
                if (described == null) {
                    throw new IllegalStateException(
                            "表 " + tableName + " 缺少字段描述：" + fieldName);
                }
                mergedFields.put(fieldName, new Mschema.FieldDef(
                        physicalField.type(),
                        physicalField.primaryKey(),
                        physicalField.nullable(),
                        mergeComment(tableName, fieldName,
                                physicalField.comment(), described.description()),
                        List.copyOf(physicalField.examples())));
            }

            mergedTables.put(tableName, new Mschema.TableDef(
                    physicalTable.comment(),
                    Collections.unmodifiableMap(mergedFields)));
        }

        return new Mschema(
                physical.dbId(),
                Collections.unmodifiableMap(mergedTables),
                List.copyOf(physical.foreignKeys()));
    }

    private static String mergeComment(
            String tableName,
            String fieldName,
            String physicalComment,
            String officialComment) {
        String physical = physicalComment == null ? "" : physicalComment.trim();
        String official = officialComment == null ? "" : officialComment.trim();
        if (physical.isEmpty()) {
            return official;
        }
        if (official.isEmpty() || physical.equals(official)) {
            return physical;
        }
        throw new IllegalStateException(
                "表 " + tableName + " 字段 " + fieldName
                        + " 的物理描述与官方描述冲突");
    }

    private static <T> void requireSameSet(
            String label,
            Set<T> physical,
            Set<T> described) {
        if (physical.equals(described)) {
            return;
        }
        Set<T> missing = new LinkedHashSet<>(physical);
        missing.removeAll(described);
        Set<T> unexpected = new LinkedHashSet<>(described);
        unexpected.removeAll(physical);
        throw new IllegalStateException(
                label + "不一致：missing=" + missing + ", unexpected=" + unexpected);
    }
}
