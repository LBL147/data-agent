package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Parsed descriptions for exactly one BIRD db_id.
 */
public record BirdSchemaDescription(
        String dbId,
        Map<String, Table> tables) {

    private static final Pattern SAFE_NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    public BirdSchemaDescription {
        dbId = requireText(dbId, "dbId");
        Objects.requireNonNull(tables, "tables 不能为空");
        if (tables.isEmpty()) {
            throw new IllegalArgumentException("tables 不能为空");
        }

        Map<String, Table> copy = new LinkedHashMap<>();
        for (Map.Entry<String, Table> entry : tables.entrySet()) {
            String tableName = requireName(entry.getKey(), "tableName");
            Table table = Objects.requireNonNull(entry.getValue(), "table 不能为空");
            if (!tableName.equals(table.name())) {
                throw new IllegalArgumentException("table key 与 name 不一致：" + tableName);
            }
            copy.put(tableName, table);
        }
        tables = Collections.unmodifiableMap(copy);
    }

    public Table table(String tableName) {
        return tables.get(requireName(tableName, "tableName"));
    }

    public record Table(
            String name,
            Map<String, Field> fields,
            Set<String> primaryKey,
            List<Mschema.FkDef> foreignKeys) {

        public Table {
            name = requireName(name, "table.name");
            Objects.requireNonNull(fields, "table.fields 不能为空");
            if (fields.isEmpty()) {
                throw new IllegalArgumentException("table.fields 不能为空");
            }

            Map<String, Field> fieldCopy = new LinkedHashMap<>();
            for (Map.Entry<String, Field> entry : fields.entrySet()) {
                String fieldName = requireName(entry.getKey(), "fieldName");
                fieldCopy.put(fieldName,
                        Objects.requireNonNull(entry.getValue(), "field 不能为空"));
            }
            fields = Collections.unmodifiableMap(fieldCopy);

            Objects.requireNonNull(primaryKey, "primaryKey 不能为空");
            Set<String> primaryKeyCopy = new LinkedHashSet<>();
            for (String column : primaryKey) {
                primaryKeyCopy.add(requireName(column, "primaryKey column"));
            }
            primaryKey = Collections.unmodifiableSet(primaryKeyCopy);

            Objects.requireNonNull(foreignKeys, "foreignKeys 不能为空");
            foreignKeys = List.copyOf(foreignKeys);
        }
    }

    public record Field(
            String type,
            String description,
            String rawExamples) {

        public Field {
            type = requireText(type, "field.type").toLowerCase(Locale.ROOT);
            description = Objects.requireNonNull(description, "field.description 不能为空").trim();
            rawExamples = Objects.requireNonNull(rawExamples, "field.rawExamples 不能为空").trim();
        }
    }

    private static String requireName(String value, String field) {
        String text = requireText(value, field);
        if (!SAFE_NAME.matcher(text).matches()) {
            throw new IllegalArgumentException(field + " 不是安全标识符：" + text);
        }
        return text;
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String text = value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return text;
    }
}
