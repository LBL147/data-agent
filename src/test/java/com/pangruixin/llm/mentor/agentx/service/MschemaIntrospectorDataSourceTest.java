package com.pangruixin.llm.mentor.agentx.service;

import com.pangruixin.llm.mentor.agentx.domain.entities.Mschema;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class MschemaIntrospectorDataSourceTest {

    @Test
    void explicitTargetIsUsedForMetadataAndAsyncExamples() throws Exception {
        DataSource main = mock(DataSource.class);
        DataSource target = mock(DataSource.class);
        JdbcTemplate targetJdbc = mock(JdbcTemplate.class);
        Connection connection = mock(Connection.class);
        DatabaseMetaData meta = mock(DatabaseMetaData.class);
        ResultSet tableRows = mock(ResultSet.class);
        ResultSet viewRows = mock(ResultSet.class);
        ResultSet columnRows = mock(ResultSet.class);
        ResultSet primaryKeyRows = mock(ResultSet.class);
        ResultSet foreignKeyRows = mock(ResultSet.class);

        when(target.getConnection()).thenReturn(connection);
        when(main.getConnection()).thenThrow(new SQLException("主数据源不应被访问"));
        when(connection.getMetaData()).thenReturn(meta);
        when(meta.getTables(anyString(), nullable(String.class), eq("%"), any(String[].class)))
                .thenReturn(tableRows, viewRows);
        when(tableRows.next()).thenReturn(true, false);
        when(tableRows.getString("TABLE_NAME")).thenReturn("drivers");
        when(tableRows.getString("REMARKS")).thenReturn("Drivers table");
        when(viewRows.next()).thenReturn(false);
        when(meta.getPrimaryKeys(anyString(), nullable(String.class), eq("drivers")))
                .thenReturn(primaryKeyRows);
        when(primaryKeyRows.next()).thenReturn(false);
        when(meta.getColumns(anyString(), nullable(String.class), eq("drivers"), eq("%")))
                .thenReturn(columnRows);
        when(columnRows.next()).thenReturn(true, false);
        when(columnRows.getString("COLUMN_NAME")).thenReturn("name");
        when(columnRows.getString("TYPE_NAME")).thenReturn("VARCHAR");
        when(columnRows.getString("IS_NULLABLE")).thenReturn("YES");
        when(columnRows.getString("REMARKS")).thenReturn("Driver name");
        when(meta.getImportedKeys(anyString(), nullable(String.class), eq("drivers")))
                .thenReturn(foreignKeyRows);
        when(foreignKeyRows.next()).thenReturn(false);
        when(targetJdbc.queryForList(anyString()))
                .thenReturn(List.of(Map.of("name", "Lewis")));

        MschemaIntrospector introspector = new MschemaIntrospector(
                main, new SensitiveFilter(false, List.of()));
        Mschema schema = introspector.readSchema(
                target, targetJdbc, "formula_1", null, List.of());

        assertEquals("formula_1", schema.dbId());
        assertEquals(List.of("Lewis"),
                schema.tables().get("drivers").fields().get("name").examples());
        verify(target).getConnection();
        verify(main, never()).getConnection();
        verify(targetJdbc).queryForList(anyString());
    }

    @Test
    void defaultReadSchemaStillUsesMainDataSource() throws Exception {
        DataSource main = mock(DataSource.class);
        Connection connection = mock(Connection.class);
        DatabaseMetaData meta = mock(DatabaseMetaData.class);
        ResultSet tableRows = mock(ResultSet.class);
        ResultSet viewRows = mock(ResultSet.class);
        when(main.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(meta);
        when(meta.getTables(anyString(), nullable(String.class), eq("%"), any(String[].class)))
                .thenReturn(tableRows, viewRows);
        when(tableRows.next()).thenReturn(false);
        when(viewRows.next()).thenReturn(false);

        MschemaIntrospector introspector = new MschemaIntrospector(
                main, new SensitiveFilter(false, List.of()));
        Mschema schema = introspector.readSchema("formula_1", null, List.of());

        assertTrue(schema.tables().isEmpty());
        verify(main).getConnection();
    }

    @Test
    void metadataOnlySkipsSampleValueQueries() throws Exception {
        DataSource target = mock(DataSource.class);
        JdbcTemplate targetJdbc = mock(JdbcTemplate.class);
        Connection connection = mock(Connection.class);
        DatabaseMetaData meta = mock(DatabaseMetaData.class);
        ResultSet tableRows = mock(ResultSet.class);
        ResultSet viewRows = mock(ResultSet.class);
        ResultSet columnRows = mock(ResultSet.class);
        ResultSet primaryKeyRows = mock(ResultSet.class);
        ResultSet foreignKeyRows = mock(ResultSet.class);

        when(target.getConnection()).thenReturn(connection);
        when(connection.getMetaData()).thenReturn(meta);
        when(meta.getTables(anyString(), nullable(String.class), eq("%"), any(String[].class)))
                .thenReturn(tableRows, viewRows);
        when(tableRows.next()).thenReturn(true, false);
        when(tableRows.getString("TABLE_NAME")).thenReturn("drivers");
        when(tableRows.getString("REMARKS")).thenReturn("Drivers table");
        when(viewRows.next()).thenReturn(false);
        when(meta.getPrimaryKeys(anyString(), nullable(String.class), eq("drivers")))
                .thenReturn(primaryKeyRows);
        when(primaryKeyRows.next()).thenReturn(false);
        when(meta.getColumns(anyString(), nullable(String.class), eq("drivers"), eq("%")))
                .thenReturn(columnRows);
        when(columnRows.next()).thenReturn(true, false);
        when(columnRows.getString("COLUMN_NAME")).thenReturn("name");
        when(columnRows.getString("TYPE_NAME")).thenReturn("VARCHAR");
        when(columnRows.getString("IS_NULLABLE")).thenReturn("YES");
        when(columnRows.getString("REMARKS")).thenReturn("Driver name");
        when(meta.getImportedKeys(anyString(), nullable(String.class), eq("drivers")))
                .thenReturn(foreignKeyRows);
        when(foreignKeyRows.next()).thenReturn(false);

        MschemaIntrospector introspector = new MschemaIntrospector(
                mock(DataSource.class), new SensitiveFilter(false, List.of()));
        Mschema schema = introspector.readSchema(
                target, targetJdbc, "formula_1", null, List.of(), false);

        assertEquals(1, schema.tables().size());
        assertTrue(schema.tables().get("drivers").fields().get("name").examples().isEmpty());
        verifyNoInteractions(targetJdbc);
    }
}
