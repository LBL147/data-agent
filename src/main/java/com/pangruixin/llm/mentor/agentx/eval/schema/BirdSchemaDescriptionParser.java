package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses the locked BIRD Schema snapshot without accepting arbitrary SQL.
 */
public final class BirdSchemaDescriptionParser {

    private static final ObjectMapper MAPPER = new ObjectMapper(
            JsonFactory.builder()
                    .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                    .build())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final TypeReference<LinkedHashMap<String, String>> ROOT_TYPE =
            new TypeReference<>() {
            };
    private static final Pattern TABLE_PATTERN = Pattern.compile(
            "(?ms)CREATE TABLE `(?<table>[A-Za-z_][A-Za-z0-9_]*)`\\s*\\(\\s*\\n"
                    + "(?<body>.*?)^\\);\\s*");
    private static final Pattern COLUMN_PATTERN = Pattern.compile(
            "^`(?<name>[A-Za-z_][A-Za-z0-9_]*)`\\s+"
                    + "(?<type>[A-Za-z][A-Za-z0-9]*(?:\\(\\d+(?:,\\d+)?\\))?)$");
    private static final Pattern PRIMARY_KEY_PATTERN = Pattern.compile(
            "^PRIMARY KEY\\s*\\((?<columns>[^)]*)\\)\\s*,?$");
    private static final Pattern FOREIGN_KEY_PATTERN = Pattern.compile(
            "^FOREIGN KEY\\s*\\(\\s*`(?<column>[A-Za-z_][A-Za-z0-9_]*)`\\s*\\)"
                    + "\\s*REFERENCES\\s*`(?<refTable>[A-Za-z_][A-Za-z0-9_]*)`"
                    + "\\s*\\(\\s*`(?<refColumn>[A-Za-z_][A-Za-z0-9_]*)`\\s*\\)\\s*,?$");
    private static final Pattern COLUMN_IDENTIFIER = Pattern.compile(
            "^`(?<name>[A-Za-z_][A-Za-z0-9_]*)`$");
    private static final Pattern EXAMPLES_PATTERN = Pattern.compile(
            "(?is)^(?<description>.*?)(?:;\\s*)?example:\\s*(?<examples>\\[.*\\])$");

    public BirdSchemaDescription parse(Path path, String dbId) {
        Objects.requireNonNull(path, "path 不能为空");
        try {
            return parse(Files.readString(path, StandardCharsets.UTF_8), dbId);
        } catch (IOException e) {
            throw new IllegalStateException("无法读取 BIRD Schema 文件：" + path, e);
        }
    }

    public BirdSchemaDescription parse(String json, String dbId) {
        String targetDbId = requireText(dbId, "dbId");
        String content = requireText(json, "json");

        LinkedHashMap<String, String> root;
        try {
            root = MAPPER.readValue(content, ROOT_TYPE);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("BIRD Schema JSON 无法解析", e);
        }
        if (!root.containsKey(targetDbId)) {
            throw new IllegalArgumentException("BIRD Schema 中不存在 db_id：" + targetDbId);
        }

        String schemaText = Objects.requireNonNull(
                root.get(targetDbId), "db schema 不能为空");
        return new BirdSchemaDescription(targetDbId, parseTables(schemaText));
    }

    private static Map<String, BirdSchemaDescription.Table> parseTables(String schemaText) {
        String normalized = normalizeNewlines(schemaText).trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("db schema 不能为空白");
        }

        Matcher matcher = TABLE_PATTERN.matcher(normalized);
        Map<String, BirdSchemaDescription.Table> tables = new LinkedHashMap<>();
        int cursor = 0;
        while (cursor < normalized.length()) {
            while (cursor < normalized.length()
                    && Character.isWhitespace(normalized.charAt(cursor))) {
                cursor++;
            }
            if (cursor >= normalized.length()) {
                break;
            }

            matcher.region(cursor, normalized.length());
            if (!matcher.lookingAt()) {
                throw new IllegalArgumentException(
                        "不支持的 Schema 内容，位置 " + cursor + "：" + excerpt(normalized, cursor));
            }

            String tableName = matcher.group("table");
            if (tables.containsKey(tableName)) {
                throw new IllegalArgumentException("重复的表定义：" + tableName);
            }
            tables.put(tableName, parseTable(tableName, matcher.group("body")));
            cursor = matcher.end();
        }

        if (tables.isEmpty()) {
            throw new IllegalArgumentException("db schema 没有 CREATE TABLE");
        }
        validateForeignKeys(tables);
        return tables;
    }

    private static BirdSchemaDescription.Table parseTable(String tableName, String body) {
        Map<String, BirdSchemaDescription.Field> fields = new LinkedHashMap<>();
        Set<String> primaryKey = null;
        List<Mschema.FkDef> foreignKeys = new ArrayList<>();

        for (String rawLine : body.lines().toList()) {
            String line = rawLine.trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("`")) {
                parseColumn(tableName, line, fields);
            } else if (line.startsWith("PRIMARY KEY")) {
                if (primaryKey != null) {
                    throw new IllegalArgumentException("表 " + tableName + " 有重复主键定义");
                }
                primaryKey = parsePrimaryKey(tableName, line);
            } else if (line.startsWith("FOREIGN KEY")) {
                foreignKeys.add(parseForeignKey(tableName, line));
            } else {
                throw new IllegalArgumentException(
                        "表 " + tableName + " 含不支持的语句：" + line);
            }
        }

        if (fields.isEmpty()) {
            throw new IllegalArgumentException("表 " + tableName + " 没有字段");
        }
        if (primaryKey == null || primaryKey.isEmpty()) {
            throw new IllegalArgumentException("表 " + tableName + " 没有主键");
        }
        for (String key : primaryKey) {
            if (!fields.containsKey(key)) {
                throw new IllegalArgumentException(
                        "表 " + tableName + " 的主键引用未知字段：" + key);
            }
        }
        for (Mschema.FkDef foreignKey : foreignKeys) {
            if (!fields.containsKey(foreignKey.column())) {
                throw new IllegalArgumentException(
                        "表 " + tableName + " 的外键引用未知字段：" + foreignKey.column());
            }
        }
        if (new LinkedHashSet<>(foreignKeys).size() != foreignKeys.size()) {
            throw new IllegalArgumentException("表 " + tableName + " 有重复外键定义");
        }

        return new BirdSchemaDescription.Table(
                tableName, fields, primaryKey, foreignKeys);
    }

    private static void parseColumn(
            String tableName,
            String line,
            Map<String, BirdSchemaDescription.Field> fields) {
        int commentIndex = line.indexOf("--");
        if (commentIndex < 0) {
            throw new IllegalArgumentException(
                    "表 " + tableName + " 的字段缺少描述/示例：" + line);
        }

        String declaration = line.substring(0, commentIndex).trim();
        if (declaration.endsWith(",")) {
            declaration = declaration.substring(0, declaration.length() - 1).trim();
        }
        Matcher matcher = COLUMN_PATTERN.matcher(declaration);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "表 " + tableName + " 的字段定义不合法：" + declaration);
        }

        String fieldName = matcher.group("name");
        if (fields.containsKey(fieldName)) {
            throw new IllegalArgumentException(
                    "表 " + tableName + " 有重复字段：" + fieldName);
        }

        String comment = line.substring(commentIndex + 2).trim();
        ParsedComment parsedComment = parseComment(tableName, fieldName, comment);
        fields.put(fieldName, new BirdSchemaDescription.Field(
                matcher.group("type"),
                parsedComment.description(),
                parsedComment.rawExamples()));
    }

    private static ParsedComment parseComment(
            String tableName,
            String fieldName,
            String comment) {
        Matcher matcher = EXAMPLES_PATTERN.matcher(comment);
        if (matcher.matches()) {
            return new ParsedComment(
                    matcher.group("description").trim(),
                    matcher.group("examples").trim());
        }
        if (comment.toLowerCase(Locale.ROOT).contains("example:")) {
            throw new IllegalArgumentException(
                    "表 " + tableName + " 字段 " + fieldName + " 的示例格式不合法");
        }
        return new ParsedComment(comment, "");
    }

    private static Set<String> parsePrimaryKey(String tableName, String line) {
        Matcher matcher = PRIMARY_KEY_PATTERN.matcher(line);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "表 " + tableName + " 的主键定义不合法：" + line);
        }

        Set<String> columns = new LinkedHashSet<>();
        String[] parts = matcher.group("columns").split(",", -1);
        for (String part : parts) {
            String column = part.trim();
            Matcher identifier = COLUMN_IDENTIFIER.matcher(column);
            if (!identifier.matches()) {
                throw new IllegalArgumentException(
                        "表 " + tableName + " 的主键字段不合法：" + column);
            }
            if (!columns.add(identifier.group("name"))) {
                throw new IllegalArgumentException(
                        "表 " + tableName + " 的主键字段重复：" + column);
            }
        }
        return columns;
    }

    private static Mschema.FkDef parseForeignKey(String tableName, String line) {
        Matcher matcher = FOREIGN_KEY_PATTERN.matcher(line);
        if (!matcher.matches()) {
            throw new IllegalArgumentException(
                    "表 " + tableName + " 的外键定义不合法：" + line);
        }
        return new Mschema.FkDef(
                tableName,
                matcher.group("column"),
                matcher.group("refTable"),
                matcher.group("refColumn"));
    }

    private static void validateForeignKeys(
            Map<String, BirdSchemaDescription.Table> tables) {
        for (BirdSchemaDescription.Table table : tables.values()) {
            for (Mschema.FkDef foreignKey : table.foreignKeys()) {
                BirdSchemaDescription.Table referenced = tables.get(foreignKey.refTable());
                if (referenced == null) {
                    throw new IllegalArgumentException(
                            "外键引用未知表：" + foreignKey.refTable());
                }
                if (!referenced.fields().containsKey(foreignKey.refColumn())) {
                    throw new IllegalArgumentException(
                            "外键引用未知字段：" + foreignKey.refTable()
                                    + "." + foreignKey.refColumn());
                }
            }
        }
    }

    private static String normalizeNewlines(String value) {
        return value.replace("\r\n", "\n").replace('\r', '\n');
    }

    private static String excerpt(String text, int cursor) {
        int end = Math.min(text.length(), cursor + 80);
        return text.substring(cursor, end).replace('\n', ' ');
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " 不能为空");
        String text = value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(field + " 不能为空白");
        }
        return text;
    }

    private record ParsedComment(String description, String rawExamples) {
    }
}
