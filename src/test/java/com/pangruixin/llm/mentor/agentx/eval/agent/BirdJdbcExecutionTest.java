package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.service.JdbcExecution;
import com.pangruixin.llm.mentor.agentx.service.ExplainPrecheckService;
import com.pangruixin.llm.mentor.agentx.service.ReadOnlyQueryRunner;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Statement;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BirdJdbcExecutionTest {
    private final AtomicLong clock = new AtomicLong();
    private final BirdRunBudget budget = new BirdRunBudget("sql-probe", BirdRunBudget.S9, clock::get);
    private final BirdJdbcExecution jdbc = new BirdJdbcExecution(budget, "tool-call");

    @Test
    void remainingTimeClampsStatementAndNeverBecomesUnlimited() throws Exception {
        var statement = mock(Statement.class);
        when(statement.executeQuery("SELECT 1")).thenReturn(mock(ResultSet.class));
        clock.set(Duration.ofMillis(17_100).toNanos());
        jdbc.query(statement, "SELECT 1", 30, 100, JdbcExecution.Scope.QUERY, 1).close();
        verify(statement).setQueryTimeout(2);
        clock.set(Duration.ofMillis(19_100).toNanos());
        var stop = assertThrows(BirdRunBudget.Stopped.class,
                () -> jdbc.query(statement, "SELECT 1", 30, 100, JdbcExecution.Scope.QUERY, 2));
        assertEquals(BirdRunBudget.Reason.JDBC_TIME_INSUFFICIENT, stop.reason());
        verify(statement, never()).setQueryTimeout(0);
        verify(statement, times(1)).executeQuery("SELECT 1");
    }

    @Test
    void transientErrorWithTooLittleTimeDoesNotStartAnotherJdbcAttempt() throws Exception {
        var source = mock(DataSource.class);
        var connection = mock(Connection.class);
        var statement = mock(Statement.class);
        when(source.getConnection()).thenReturn(connection);
        when(connection.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)).thenReturn(statement);
        when(statement.executeQuery("SELECT 1")).thenAnswer(invocation -> {
            clock.set(Duration.ofMillis(18_900).toNanos());
            throw new SQLException("fixture conflict", "40001", 1213);
        });
        var runner = new ReadOnlyQueryRunner(source);
        ReflectionTestUtils.setField(runner, "maxRows", 200);
        ReflectionTestUtils.setField(runner, "timeoutSeconds", 30);

        var stop = assertThrows(BirdRunBudget.Stopped.class, () -> runner.execute(source, "SELECT 1", jdbc));
        assertEquals(BirdRunBudget.Reason.JDBC_TIME_INSUFFICIENT, stop.reason());
        assertEquals(1, budget.counts().get("jdbc_attempt"));
        assertNull(budget.counts().get("jdbc_retry_wait"));
        verify(source, times(1)).getConnection();
        verify(connection).close();
        assertTrue(budget.events().stream().anyMatch(row -> "jdbc_failure".equals(row.get("event"))
                && "40001".equals(row.get("sql_state")) && "tool-call".equals(row.get("call_id"))));
    }

    @Test
    void explainRetainsObservedQueryTimeoutAndDoesNotFailOpen() throws Exception {
        var source = mock(DataSource.class);
        var connection = mock(Connection.class);
        var statement = mock(Statement.class);
        when(source.getConnection()).thenReturn(connection);
        when(connection.createStatement(ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY)).thenReturn(statement);
        when(statement.executeQuery("EXPLAIN SELECT 1")).thenThrow(new SQLTimeoutException("fixture timeout", "S1T00"));
        var precheck = new ExplainPrecheckService(source);
        ReflectionTestUtils.setField(precheck, "timeoutSeconds", 5);

        assertFalse(precheck.check(source, "SELECT 1", jdbc).allowed());
        assertEquals("explain:jdbc_explain", jdbc.finalError().stage());
        assertEquals("S1T00", jdbc.finalError().sqlState());
        assertFalse(jdbc.finalStatementTimeout());
    }

    @Test
    void connectionArrivingAfterTheWaitIsReleasedWithoutBeingHandedToTheCaller() throws Exception {
        var source = mock(DataSource.class);
        var connection = mock(Connection.class);
        var release = new CountDownLatch(1);
        when(source.getConnection()).thenAnswer(invocation -> {
            boolean ready = false;
            while (!ready) {
                try {
                    release.await();
                    ready = true;
                } catch (InterruptedException ignored) {
                    // Model a driver that can still return a connection after local cancellation.
                }
            }
            return connection;
        });
        var shortBudget = new BirdRunBudget("pool-wait",
                new BirdRunBudget.Limits(Duration.ofMillis(500), 8, 9, Duration.ofSeconds(15), 3), System::nanoTime);
        var execution = new BirdJdbcExecution(shortBudget, "preflight");
        try {
            var stopped = assertThrows(BirdRunBudget.Stopped.class,
                    () -> execution.connect(source, JdbcExecution.Scope.PREFLIGHT, 0));
            assertEquals(BirdRunBudget.Reason.QUESTION_TIMEOUT, stopped.reason());
            verify(connection, never()).createStatement();
        } finally {
            release.countDown();
        }
        verify(connection, timeout(2000)).close();
    }
}
