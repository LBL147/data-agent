package com.pangruixin.llm.mentor.agentx.eval.query;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.DecimalNode;
import com.pangruixin.llm.mentor.agentx.service.SqlSafetyGuard;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.time.Duration;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Reads complete JDBC results and compares sets of positional rows. */
public final class BirdSqlVerifier {
    public static final String COMPARATOR = "bird-jdbc-row-set-v1";
    public static final int QUERY_TIMEOUT_SECONDS = 30;
    private static final SqlSafetyGuard READ_ONLY_GUARD =
            new SqlSafetyGuard(Long.MAX_VALUE, Integer.MAX_VALUE);
    private static final ObjectMapper JSON = new ObjectMapper();

    public record Execution(String status, String error, long durationMs,
                            List<String> columns, ArrayNode rows) {}

    public record Comparison(boolean equal, Set<JsonNode> onlyPrediction,
                             Set<JsonNode> onlyGold) {}

    private BirdSqlVerifier() {}

    public static Execution execute(Connection connection, String sql) {
        long start = System.nanoTime();
        var admission = READ_ONLY_GUARD.validateUnbounded(sql);
        if (!admission.valid()) {
            return new Execution("blocked", admission.reason(), elapsed(start), null, null);
        }

        try (var statement = connection.createStatement()) {
            statement.setQueryTimeout(QUERY_TIMEOUT_SECONDS);
            statement.setMaxRows(0);
            try (var result = statement.executeQuery(sql)) {
                var metadata = result.getMetaData();
                String[] columns = new String[metadata.getColumnCount()];
                for (int index = 0; index < columns.length; index++) {
                    columns[index] = metadata.getColumnLabel(index + 1);
                }
                var rows = JSON.createArrayNode();
                while (result.next()) {
                    var row = rows.addArray();
                    for (int index = 1; index <= columns.length; index++) {
                        row.add(toCell(result.getObject(index)));
                    }
                }
                return new Execution("success", null, elapsed(start), Arrays.asList(columns), rows);
            }
        } catch (SQLException e) {
            boolean timeout = e instanceof SQLTimeoutException || "HYT00".equals(e.getSQLState())
                    || e.getErrorCode() == 3024;
            String error = "SQLState " + e.getSQLState() + ", code " + e.getErrorCode() + ": " + e.getMessage();
            return new Execution(timeout ? "timeout" : "error", error, elapsed(start), null, null);
        }
    }

    public static Comparison compare(ArrayNode prediction, ArrayNode gold) {
        Set<JsonNode> predictionRows = new LinkedHashSet<>();
        Set<JsonNode> goldRows = new LinkedHashSet<>();
        prediction.forEach(predictionRows::add);
        gold.forEach(goldRows::add);
        Set<JsonNode> onlyPrediction = new LinkedHashSet<>(predictionRows);
        onlyPrediction.removeAll(goldRows);
        Set<JsonNode> onlyGold = new LinkedHashSet<>(goldRows);
        onlyGold.removeAll(predictionRows);
        return new Comparison(onlyPrediction.isEmpty() && onlyGold.isEmpty(),
                Collections.unmodifiableSet(onlyPrediction), Collections.unmodifiableSet(onlyGold));
    }

    private static JsonNode toCell(Object value) {
        if (value instanceof Number number) {
            return DecimalNode.valueOf(new BigDecimal(number.toString()));
        }
        if (value instanceof java.util.Date || value instanceof java.time.temporal.TemporalAccessor) {
            return JSON.getNodeFactory().textNode(value.toString());
        }
        return JSON.valueToTree(value);
    }

    private static long elapsed(long start) {
        return Duration.ofNanos(System.nanoTime() - start).toMillis();
    }
}
