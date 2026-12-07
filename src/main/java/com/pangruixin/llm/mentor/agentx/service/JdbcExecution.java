package com.pangruixin.llm.mentor.agentx.service;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Optional execution boundary for the isolated evaluation path. */
public interface JdbcExecution {
    JdbcExecution DIRECT = new JdbcExecution() {};

    enum Scope { PREFLIGHT, EXPLAIN, QUERY }

    enum Resource { CONNECTION, STATEMENT, RESULT_SET }

    default Lease<Connection> connect(DataSource dataSource, Scope scope, int attempt) throws SQLException {
        return track(dataSource.getConnection(), Connection::close, Resource.CONNECTION, scope, attempt);
    }

    default Lease<ResultSet> query(Statement statement, String sql, int timeoutSeconds, int maxRows,
                                   Scope scope, int attempt) throws SQLException {
        statement.setQueryTimeout(timeoutSeconds);
        if (maxRows > 0) statement.setMaxRows(maxRows);
        return track(statement.executeQuery(sql), ResultSet::close, Resource.RESULT_SET, scope, attempt);
    }

    default <T> T read(Scope scope, int attempt, SqlCall<T> read) throws SQLException {
        return read.call();
    }

    default void waitBeforeRetry(int nextAttempt, long millis) throws InterruptedException {
        Thread.sleep(millis);
    }

    default void failure(Scope scope, int attempt, SQLException error, boolean willRetry) {}

    default boolean executionTimedOut(SQLException error) { return false; }

    default <T> Lease<T> track(T value, SqlClose<T> close, Resource resource, Scope scope, int attempt) {
        return new Lease<>(value, close);
    }

    @FunctionalInterface
    interface SqlCall<T> {
        T call() throws SQLException;
    }

    @FunctionalInterface
    interface SqlClose<T> {
        void close(T value) throws SQLException;
    }

    record Lease<T>(T value, SqlClose<T> closer) implements AutoCloseable {
        @Override
        public void close() throws SQLException { closer.close(value); }
    }

    /** Admission closed while a JDBC flow was in progress. */
    class Aborted extends IllegalStateException {
        protected Aborted(String message) { super(message); }
    }
}
