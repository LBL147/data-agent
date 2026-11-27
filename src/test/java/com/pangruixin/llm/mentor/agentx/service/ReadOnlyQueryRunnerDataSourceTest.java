package com.pangruixin.llm.mentor.agentx.service;

import com.pangruixin.llm.mentor.agentx.domain.entities.SqlResult;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReadOnlyQueryRunnerDataSourceTest {

    @Test
    void defaultExecuteUsesMainDataSource() throws Exception {
        DataSource main = mock(DataSource.class);
        stubSuccessfulQuery(main);
        ReadOnlyQueryRunner runner = runner(main);

        SqlResult result = runner.execute("SELECT 1");

        assertTrue(result.success());
        assertEquals(List.of("value"), result.columns());
        assertEquals(1, result.rowCount());
        verify(main).getConnection();
    }

    @Test
    void explicitExecuteUsesTargetAndNeverMainDataSource() throws Exception {
        DataSource main = mock(DataSource.class);
        DataSource target = mock(DataSource.class);
        stubSuccessfulQuery(target);
        when(main.getConnection()).thenThrow(new SQLException("主数据源不应被访问"));
        ReadOnlyQueryRunner runner = runner(main);

        SqlResult result = runner.execute(target, "SELECT 1");

        assertTrue(result.success());
        verify(target).getConnection();
        verify(main, never()).getConnection();
    }

    @Test
    void concurrentExplicitCallsKeepTheirOwnDataSources() throws Exception {
        DataSource main = mock(DataSource.class);
        DataSource first = mock(DataSource.class);
        DataSource second = mock(DataSource.class);
        stubSuccessfulQuery(first);
        stubSuccessfulQuery(second);
        when(main.getConnection()).thenThrow(new SQLException("主数据源不应被访问"));
        ReadOnlyQueryRunner runner = runner(main);

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            Future<SqlResult> firstResult = pool.submit(() -> {
                ready.countDown();
                start.await();
                return runner.execute(first, "SELECT 1");
            });
            Future<SqlResult> secondResult = pool.submit(() -> {
                ready.countDown();
                start.await();
                return runner.execute(second, "SELECT 1");
            });

            assertTrue(ready.await(2, TimeUnit.SECONDS));
            start.countDown();

            assertTrue(firstResult.get(5, TimeUnit.SECONDS).success());
            assertTrue(secondResult.get(5, TimeUnit.SECONDS).success());
            verify(first).getConnection();
            verify(second).getConnection();
            verify(main, never()).getConnection();
        } finally {
            start.countDown();
            pool.shutdownNow();
        }
    }

    private static ReadOnlyQueryRunner runner(DataSource dataSource) {
        ReadOnlyQueryRunner runner = new ReadOnlyQueryRunner(dataSource);
        ReflectionTestUtils.setField(runner, "maxRows", 200);
        ReflectionTestUtils.setField(runner, "timeoutSeconds", 30);
        return runner;
    }

    private static void stubSuccessfulQuery(DataSource dataSource) throws SQLException {
        Connection connection = mock(Connection.class);
        Statement statement = mock(Statement.class);
        ResultSet resultSet = mock(ResultSet.class);
        ResultSetMetaData meta = mock(ResultSetMetaData.class);
        when(dataSource.getConnection()).thenReturn(connection);
        when(connection.createStatement(
                ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)).thenReturn(statement);
        when(statement.executeQuery(anyString())).thenReturn(resultSet);
        when(resultSet.getMetaData()).thenReturn(meta);
        when(meta.getColumnCount()).thenReturn(1);
        when(meta.getColumnLabel(1)).thenReturn("value");
        when(meta.getTableName(1)).thenReturn("formula_1");
        when(meta.getColumnName(1)).thenReturn("value");
        when(resultSet.next()).thenReturn(true, false);
        when(resultSet.getObject(1)).thenReturn("ok");
    }
}
