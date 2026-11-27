package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EvaluationSchemaSampleCollectorTest {

    private final EvaluationSchemaSampleCollector collector =
            new EvaluationSchemaSampleCollector();

    @Test
    void collectsSanitizedDeterministicValuesAndClearsExistingExamples() throws Exception {
        Mschema schema = schema(
                "drivers",
                fields(
                        "name", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, "", "old"),
                        "email", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, "", "old@example.com"),
                        "age", EvaluationSchemaTestFixtures.field(
                                "INT", false, true, "", "99")));
        JdbcMocks jdbc = jdbcMocks();
        when(jdbc.resultSet.next())
                .thenReturn(true, true, true, true, true, true, false);
        when(jdbc.resultSet.getString(1)).thenReturn(
                " Max ", "Lewis", "bad\nvalue", "Max", "x".repeat(31), "");
        when(jdbc.statement.executeQuery(anyString())).thenReturn(jdbc.resultSet);

        Mschema actual = collector.collect(
                jdbc.dataSource,
                schema,
                new EvaluationSamplePolicy(3, 30, 10, 2));

        Map<String, Mschema.FieldDef> fields =
                actual.tables().get("drivers").fields();
        assertEquals(List.of("Lewis", "Max"), fields.get("name").examples());
        assertEquals(List.of(), fields.get("email").examples());
        assertEquals(List.of(), fields.get("age").examples());

        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(jdbc.statement).executeQuery(sql.capture());
        assertTrue(sql.getValue().startsWith("SELECT DISTINCT `name`"));
        assertTrue(sql.getValue().contains("FROM `sample_db`.`drivers`"));
        assertTrue(sql.getValue().contains("ORDER BY `name`"));
        assertTrue(sql.getValue().endsWith("LIMIT 3"));
        verify(jdbc.connection).setReadOnly(true);
        verify(jdbc.statement).setQueryTimeout(2);
        verify(jdbc.statement).setMaxRows(3);
    }

    @Test
    void skipsSensitiveAndUnsupportedColumnsWithoutOpeningConnection() throws Exception {
        Mschema schema = schema(
                "users",
                fields(
                        "email", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, "", "old@example.com"),
                        "phone_number", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, "", "123"),
                        "password_hash", EvaluationSchemaTestFixtures.field(
                                "CHAR", false, true, "", "hash"),
                        "age", EvaluationSchemaTestFixtures.field(
                                "INT", false, true, "", "42")));
        DataSource dataSource = mock(DataSource.class);

        Mschema actual = collector.collect(
                dataSource, schema, EvaluationSamplePolicy.DEFAULT);

        for (Mschema.FieldDef field
                : actual.tables().get("users").fields().values()) {
            assertEquals(List.of(), field.examples());
        }
        verify(dataSource, never()).getConnection();
    }

    @Test
    void honorsGlobalBudgetInStableTableAndColumnOrder() throws Exception {
        Mschema schema = schema(
                "sample",
                fields(
                        "beta", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, ""),
                        "alpha", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, "")));
        JdbcMocks jdbc = jdbcMocks();
        when(jdbc.resultSet.next()).thenReturn(true, true, false);
        when(jdbc.resultSet.getString(1)).thenReturn("b", "a");
        when(jdbc.statement.executeQuery(anyString())).thenReturn(jdbc.resultSet);

        Mschema actual = collector.collect(
                jdbc.dataSource,
                schema,
                new EvaluationSamplePolicy(2, 30, 2, 2));

        Map<String, Mschema.FieldDef> fields =
                actual.tables().get("sample").fields();
        assertEquals(List.of("a", "b"), fields.get("alpha").examples());
        assertEquals(List.of(), fields.get("beta").examples());
        verify(jdbc.statement, times(1)).executeQuery(anyString());
    }

    @Test
    void failsClosedWhenAnyEligibleColumnFails() throws Exception {
        Mschema schema = schema(
                "drivers",
                fields(
                        "name", EvaluationSchemaTestFixtures.field(
                                "VARCHAR", false, true, "")));
        JdbcMocks jdbc = jdbcMocks();
        when(jdbc.statement.executeQuery(anyString()))
                .thenThrow(new SQLException("boom"));

        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> collector.collect(
                        jdbc.dataSource, schema, EvaluationSamplePolicy.DEFAULT));

        assertTrue(error.getMessage().contains("drivers.name"));
        assertTrue(error.getCause() instanceof SQLException);
    }

    private static Mschema schema(
            String tableName,
            Map<String, Mschema.FieldDef> fields) {
        Map<String, Mschema.TableDef> tables = new LinkedHashMap<>();
        tables.put(tableName, EvaluationSchemaTestFixtures.table("", fields));
        return new Mschema("sample_db", tables, List.of());
    }

    private static Map<String, Mschema.FieldDef> fields(
            Object... definitions) {
        Map<String, Mschema.FieldDef> fields = new LinkedHashMap<>();
        for (int index = 0; index < definitions.length; index += 2) {
            fields.put(
                    (String) definitions[index],
                    (Mschema.FieldDef) definitions[index + 1]);
        }
        return fields;
    }

    private static JdbcMocks jdbcMocks() throws SQLException {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement()).thenReturn(statement);
        return new JdbcMocks(dataSource, connection, statement, resultSet);
    }

    private record JdbcMocks(
            DataSource dataSource,
            Connection connection,
            Statement statement,
            ResultSet resultSet) {
    }
}
