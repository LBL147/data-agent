package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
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
 * Collects bounded sample values from an already validated evaluation target.
 *
 * <p>This collector is intentionally separate from the business
 * {@code MschemaIntrospector}: it uses deterministic ordering, explicit
 * budgets, an evaluation-only sensitive-column denylist, and fail-closed
 * behavior.</p>
 */
public final class EvaluationSchemaSampleCollector {

    private static final Set<String> SAMPLE_TYPES = Set.of(
            "VARCHAR", "CHAR", "ENUM", "SET", "TINYTEXT", "TEXT", "MEDIUMTEXT");

    private static final List<String> SENSITIVE_TOKENS = List.of(
            "password", "passwd", "pwd", "secret", "token", "credential",
            "api_key", "apikey", "ssn", "social_security", "id_card",
            "identity_card", "passport", "email", "phone", "mobile",
            "telephone", "address", "bank_account", "card_number",
            "credit_card", "iban");

    private static final Pattern SENSITIVE_NAME = Pattern.compile(
            "(?i)(^|[^a-z0-9])(?:"
                    + String.join("|", SENSITIVE_TOKENS)
                    + ")([^a-z0-9]|$)");

    public Mschema collect(
            DataSource target,
            Mschema schema,
            EvaluationSamplePolicy policy) {
        Objects.requireNonNull(target, "target 不能为空");
        Objects.requireNonNull(schema, "schema 不能为空");
        Objects.requireNonNull(policy, "policy 不能为空");

        List<ColumnTarget> targets = sampleTargets(schema);
        Map<ColumnKey, List<String>> sampled = new LinkedHashMap<>();
        if (!targets.isEmpty()) {
            try (Connection connection = target.getConnection()) {
                connection.setReadOnly(true);
                int remaining = policy.maxTotalValues();
                for (ColumnTarget column : targets) {
                    if (remaining == 0) {
                        break;
                    }
                    List<String> values = sampleColumn(
                            connection, schema.dbId(), column, policy);
                    if (values.size() > remaining) {
                        values = List.copyOf(values.subList(0, remaining));
                    }
                    sampled.put(column.key(), values);
                    remaining -= values.size();
                }
            } catch (SQLException e) {
                throw new IllegalStateException(
                        "评测样例采集失败：" + e.getMessage(), e);
            }
        }
        return withSamples(schema, sampled);
    }

    private static List<ColumnTarget> sampleTargets(Mschema schema) {
        List<ColumnTarget> targets = new ArrayList<>();
        schema.tables().keySet().stream().sorted().forEach(tableName -> {
            Mschema.TableDef table = schema.tables().get(tableName);
            table.fields().keySet().stream().sorted().forEach(fieldName -> {
                Mschema.FieldDef field = table.fields().get(fieldName);
                if (SAMPLE_TYPES.contains(field.type().toUpperCase(Locale.ROOT))
                        && !isSensitiveName(tableName, fieldName)) {
                    targets.add(new ColumnTarget(tableName, fieldName));
                }
            });
        });
        return targets;
    }

    private static List<String> sampleColumn(
            Connection connection,
            String dbId,
            ColumnTarget column,
            EvaluationSamplePolicy policy) {
        String quotedColumn = quoteIdentifier(column.column());
        String sql = "SELECT DISTINCT " + quotedColumn
                + " FROM " + quoteIdentifier(dbId) + "." + quoteIdentifier(column.table())
                + " WHERE " + quotedColumn + " IS NOT NULL"
                + " ORDER BY " + quotedColumn
                + " LIMIT " + policy.maxValuesPerColumn();

        try (Statement statement = connection.createStatement()) {
            statement.setQueryTimeout(policy.queryTimeoutSeconds());
            statement.setMaxRows(policy.maxValuesPerColumn());
            try (ResultSet resultSet = statement.executeQuery(sql)) {
                Set<String> unique = new LinkedHashSet<>();
                while (resultSet.next() && unique.size() < policy.maxValuesPerColumn()) {
                    String value = sanitize(resultSet.getString(1), policy);
                    if (value != null) {
                        unique.add(value);
                    }
                }
                List<String> values = new ArrayList<>(unique);
                values.sort(String::compareTo);
                return List.copyOf(values);
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "评测样例采集失败：" + column.table() + "." + column.column(), e);
        }
    }

    private static Mschema withSamples(
            Mschema source,
            Map<ColumnKey, List<String>> sampled) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        for (Map.Entry<String, Mschema.TableDef> tableEntry : source.tables().entrySet()) {
            String tableName = tableEntry.getKey();
            Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
            for (Map.Entry<String, Mschema.FieldDef> fieldEntry
                    : tableEntry.getValue().fields().entrySet()) {
                String fieldName = fieldEntry.getKey();
                Mschema.FieldDef field = fieldEntry.getValue();
                fields.put(fieldName, new Mschema.FieldDef(
                        field.type(),
                        field.primaryKey(),
                        field.nullable(),
                        field.comment(),
                        List.copyOf(sampled.getOrDefault(
                                new ColumnKey(tableName, fieldName), List.of()))));
            }
            tables.put(tableName, new Mschema.TableDef(
                    tableEntry.getValue().comment(),
                    Collections.unmodifiableMap(fields)));
        }
        return new Mschema(
                source.dbId(),
                Collections.unmodifiableMap(tables),
                List.copyOf(source.foreignKeys()));
    }

    private static String sanitize(
            String raw,
            EvaluationSamplePolicy policy) {
        if (raw == null) {
            return null;
        }
        String value = raw.strip();
        if (value.isEmpty()
                || value.codePointCount(0, value.length()) > policy.maxValueCodePoints()
                || containsForbiddenCharacter(value)) {
            return null;
        }
        return value;
    }

    private static boolean containsForbiddenCharacter(String value) {
        return value.codePoints().anyMatch(codePoint -> {
            int type = Character.getType(codePoint);
            return Character.isISOControl(codePoint)
                    || type == Character.FORMAT
                    || type == Character.LINE_SEPARATOR
                    || type == Character.PARAGRAPH_SEPARATOR;
        });
    }

    private static boolean isSensitiveName(String tableName, String columnName) {
        String normalized = normalizeName(tableName + "." + columnName);
        return SENSITIVE_NAME.matcher(normalized).find();
    }

    private static String normalizeName(String value) {
        return value.replaceAll("([a-z0-9])([A-Z])", "$1_$2")
                .toLowerCase(Locale.ROOT);
    }

    private static String quoteIdentifier(String value) {
        if (value == null || value.isBlank() || value.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("数据库标识符不合法");
        }
        return "`" + value.replace("`", "``") + "`";
    }

    private record ColumnTarget(String table, String column) {
        private ColumnKey key() {
            return new ColumnKey(table, column);
        }
    }

    private record ColumnKey(String table, String column) {
    }
}
