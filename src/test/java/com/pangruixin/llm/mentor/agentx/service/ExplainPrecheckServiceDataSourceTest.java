package com.pangruixin.llm.mentor.agentx.service;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExplainPrecheckServiceDataSourceTest {

    @Test
    void defaultCheckUsesMainDataSource() throws Exception {
        DataSource main = mock(DataSource.class);
        stubEmptyExplain(main);
        ExplainPrecheckService service = service(main);

        assertTrue(service.check("SELECT 1").allowed());

        verify(main).getConnection();
    }

    @Test
    void explicitCheckUsesTargetAndNeverMainDataSource() throws Exception {
        DataSource main = mock(DataSource.class);
        DataSource target = mock(DataSource.class);
        stubEmptyExplain(target);
        when(main.getConnection()).thenThrow(new SQLException("主数据源不应被访问"));
        ExplainPrecheckService service = service(main);

        assertTrue(service.check(target, "SELECT 1").allowed());

        verify(target).getConnection();
        verify(main, never()).getConnection();
    }

    @Test
    void explicitCheckRejectsNullDataSource() {
        ExplainPrecheckService service = service(mock(DataSource.class));

        assertThrows(NullPointerException.class,
                () -> service.check((DataSource) null, "SELECT 1"));
    }

    private static ExplainPrecheckService service(DataSource dataSource) {
        ExplainPrecheckService service = new ExplainPrecheckService(dataSource);
        ReflectionTestUtils.setField(service, "timeoutSeconds", 5);
        ReflectionTestUtils.setField(service, "maxEstimatedRows", 100000L);
        return service;
    }

    private static void stubEmptyExplain(DataSource dataSource) throws SQLException {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet resultSet = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement(
                ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)).thenReturn(statement);
        when(statement.executeQuery(anyString())).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(false);
    }
}
