package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;

/**
 * Restores exact MySQL column types in an evaluation snapshot.
 *
 * <p>JDBC {@code DatabaseMetaData.getColumns} exposes a base type such as
 * {@code VARCHAR}, while the official BIRD Schema records {@code varchar(256)}.
 * This evaluation-only step reads {@code information_schema.COLUMNS.COLUMN_TYPE}
 * from the same read-only target connection and replaces only the type field.
 * It fails closed on missing, unexpected, duplicate, or blank column types.</p>
 */
final class EvaluationColumnTypeEnricher {

    private static final String COLUMN_TYPE_SQL = """
            SELECT TABLE_NAME, COLUMN_NAME, COLUMN_TYPE
            FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = ?
            ORDER BY TABLE_NAME, ORDINAL_POSITION
            """;

    Mschema enrich(DataSource dataSource, Mschema schema) {
        Objects.requireNonNull(dataSource, "dataSource 不能为空");
        Objects.requireNonNull(schema, "schema 不能为空");

        Map<ColumnKey, String> exactTypes = readExactTypes(
                dataSource, schema.dbId());
        Set<ColumnKey> expectedColumns = expectedColumns(schema);
        if (!expectedColumns.equals(exactTypes.keySet())) {
            Set<ColumnKey> missing = new LinkedHashSet<>(expectedColumns);
            missing.removeAll(exactTypes.keySet());
            Set<ColumnKey> unexpected = new LinkedHashSet<>(exactTypes.keySet());
            unexpected.removeAll(expectedColumns);
            throw new IllegalStateException(
                    "information_schema 列集合不一致：missing=" + missing
                            + ", unexpected=" + unexpected);
        }

        Map<String, Mschema.TableDef> tables = new TreeMap<>();
        for (Map.Entry<String, Mschema.TableDef> tableEntry
                : schema.tables().entrySet()) {
            String tableName = tableEntry.getKey();
            Map<String, Mschema.FieldDef> fields = new TreeMap<>();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : tableEntry.getValue().fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                String exactType = exactTypes.get(
                        new ColumnKey(tableName, fieldName));
                if (exactType == null || exactType.isBlank()) {
                    throw new IllegalStateException(
                            "缺少精确列类型：" + tableName + "." + fieldName);
                }
                Mschema.FieldDef field = fieldEntry.getValue();
                fields.put(fieldName, new Mschema.FieldDef(
                        exactType,
                        field.primaryKey(),
                        field.nullable(),
                        field.comment(),
                        field.examples()));
            }
            tables.put(tableName, new Mschema.TableDef(
                    tableEntry.getValue().comment(),
                    java.util.Collections.unmodifiableMap(fields)));
        }

        return new Mschema(
                schema.dbId(),
                java.util.Collections.unmodifiableMap(tables),
                schema.foreignKeys());
    }

    private static Map<ColumnKey, String> readExactTypes(
            DataSource dataSource,
            String dbId) {
        Map<ColumnKey, String> types = new LinkedHashMap<>();
        try (Connection connection = dataSource.getConnection()) {
            if (!connection.isReadOnly()) {
                throw new IllegalStateException(
                        "精确列类型采集必须使用只读连接");
            }
            try (PreparedStatement statement =
                         connection.prepareStatement(COLUMN_TYPE_SQL)) {
                statement.setString(1, dbId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        String table = resultSet.getString("TABLE_NAME");
                        String column = resultSet.getString("COLUMN_NAME");
                        String columnType = resultSet.getString("COLUMN_TYPE");
                        if (table == null || table.isBlank()
                                || column == null || column.isBlank()
                                || columnType == null || columnType.isBlank()) {
                            throw new IllegalStateException(
                                    "information_schema 返回空白列类型");
                        }
                        String previous = types.put(
                                new ColumnKey(table.trim(), column.trim()),
                                columnType.trim());
                        if (previous != null) {
                            throw new IllegalStateException(
                                    "information_schema 返回重复列："
                                            + table + "." + column);
                        }
                    }
                }
            }
        } catch (SQLException ex) {
            throw new IllegalStateException(
                    "读取精确列类型失败：" + ex.getMessage(), ex);
        }
        if (types.isEmpty()) {
            throw new IllegalStateException(
                    "information_schema 没有返回任何列类型");
        }
        return types;
    }

    private static Set<ColumnKey> expectedColumns(Mschema schema) {
        Set<ColumnKey> columns = new LinkedHashSet<>();
        for (Map.Entry<String, Mschema.TableDef> tableEntry
                : schema.tables().entrySet()) {
            for (String fieldName : tableEntry.getValue().fields().keySet()) {
                columns.add(new ColumnKey(tableEntry.getKey(), fieldName));
            }
        }
        return columns;
    }

    private record ColumnKey(String table, String column) {
    }
}
