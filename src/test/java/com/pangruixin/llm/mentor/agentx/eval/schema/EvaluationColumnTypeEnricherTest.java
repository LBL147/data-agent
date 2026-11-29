package com.pangruixin.llm.mentor.agentx.eval.schema;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EvaluationColumnTypeEnricherTest {

    private final EvaluationColumnTypeEnricher enricher =
            new EvaluationColumnTypeEnricher();

    @Test
    void replacesBaseTypesWithExactColumnTypesAndPreservesOtherMetadata()
            throws Exception {
        DataSource dataSource = dataSource(
                true,
                row("drivers", "driverId", "int"),
                row("drivers", "forename", "varchar(256)"));
        Mschema schema = schema(
                field("INT", true, false, "identifier", List.of()),
                field("VARCHAR", false, true, "first name", List.of("Lewis", "Max")));

        Mschema result = enricher.enrich(dataSource, schema);

        assertEquals("int",
                result.tables().get("drivers").fields().get("driverId").type());
        assertEquals("varchar(256)",
                result.tables().get("drivers").fields().get("forename").type());
        assertEquals("first name",
                result.tables().get("drivers").fields().get("forename").comment());
        assertEquals(List.of("Lewis", "Max"),
                result.tables().get("drivers").fields().get("forename").examples());
        assertEquals(schema.foreignKeys(), result.foreignKeys());
    }

    @Test
    void rejectsMissingOrUnexpectedColumns() throws Exception {
        Mschema schema = schema(
                field("INT", true, false, "", List.of()),
                field("VARCHAR", false, true, "", List.of()));

        IllegalStateException missing = assertThrows(
                IllegalStateException.class,
                () -> enricher.enrich(
                        dataSource(true, row("drivers", "driverId", "int")),
                        schema));
        assertEquals(true, missing.getMessage().contains("missing="));

        IllegalStateException unexpected = assertThrows(
                IllegalStateException.class,
                () -> enricher.enrich(
                        dataSource(
                                true,
                                row("drivers", "driverId", "int"),
                                row("drivers", "forename", "varchar(256)"),
                                row("drivers", "extra", "text")),
                        schema));
        assertEquals(true, unexpected.getMessage().contains("unexpected="));
    }

    @Test
    void rejectsDuplicateAndBlankColumnTypes() throws Exception {
        Mschema schema = schema(
                field("INT", true, false, "", List.of()));

        assertThrows(
                IllegalStateException.class,
                () -> enricher.enrich(
                        dataSource(
                                true,
                                row("drivers", "driverId", "int"),
                                row("drivers", "driverId", "bigint")),
                        schema));
        assertThrows(
                IllegalStateException.class,
                () -> enricher.enrich(
                        dataSource(true, row("drivers", "driverId", " ")),
                        schema));
    }

    @Test
    void rejectsNonReadOnlyConnection() throws Exception {
        DataSource dataSource = dataSource(
                false,
                row("drivers", "driverId", "int"));
        Mschema schema = schema(
                field("INT", true, false, "", List.of()));

        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                () -> enricher.enrich(dataSource, schema));
        assertEquals(true, error.getMessage().contains("只读连接"));
    }

    private static DataSource dataSource(
            boolean readOnly,
            ColumnRow... rows) throws Exception {
        DataSource dataSource = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        PreparedStatement statement = mock(PreparedStatement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.isReadOnly()).thenReturn(readOnly);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(resultSet);

        Boolean[] next = new Boolean[rows.length + 1];
        for (int index = 0; index < rows.length; index++) {
            next[index] = true;
        }
        next[rows.length] = false;
        when(resultSet.next()).thenReturn(next[0], java.util.Arrays.copyOfRange(
                next, 1, next.length));
        if (rows.length > 0) {
            for (String column : List.of("TABLE_NAME", "COLUMN_NAME", "COLUMN_TYPE")) {
                String[] values = java.util.Arrays.stream(rows)
                        .map(row -> switch (column) {
                            case "TABLE_NAME" -> row.table();
                            case "COLUMN_NAME" -> row.column();
                            default -> row.type();
                        })
                        .toArray(String[]::new);
                when(resultSet.getString(column)).thenReturn(
                        values[0], java.util.Arrays.copyOfRange(
                                values, 1, values.length));
            }
        }
        return dataSource;
    }

    private static Mschema schema(Mschema.FieldDef... fields) {
        Map<String, Mschema.FieldDef> driverFields = new java.util.LinkedHashMap<>();
        driverFields.put("driverId", fields[0]);
        if (fields.length > 1) {
            driverFields.put("forename", fields[1]);
        }
        return new Mschema(
                "formula_1",
                Map.of("drivers", new Mschema.TableDef("drivers", driverFields)),
                List.of());
    }

    private static Mschema.FieldDef field(
            String type,
            boolean primaryKey,
            boolean nullable,
            String comment,
            List<String> examples) {
        return new Mschema.FieldDef(
                type, primaryKey, nullable, comment, examples);
    }

    private static ColumnRow row(String table, String column, String type) {
        return new ColumnRow(table, column, type);
    }

    private record ColumnRow(String table, String column, String type) {
    }
}
