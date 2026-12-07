package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.service.JdbcExecution;

import javax.sql.DataSource;
import java.net.SocketTimeoutException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.sql.Statement;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Adds BIRD evidence and remaining-time checks to the existing JDBC execution path. */
final class BirdJdbcExecution implements JdbcExecution {
    private static final Duration CONNECTION_LIMIT = Duration.ofSeconds(5);
    private final BirdRunBudget budget;
    private final String callId;
    private SQLException observedError;
    private String errorPhase;
    private BirdRunBudget.SqlError finalError;
    private boolean finalStatementTimeout;

    BirdJdbcExecution(BirdRunBudget budget, String callId) {
        this.budget = budget;
        this.callId = callId;
    }

    @Override
    public Lease<Connection> connect(DataSource dataSource, Scope scope, int attempt) throws SQLException {
        var details = details(scope, attempt);
        details.put("phase", "connection");
        long remaining = scope == Scope.QUERY ? requireJdbcSecond("jdbc_attempt", details)
                : budget.remaining("jdbc_connection", callId).toNanos();
        long permitted = Math.min(remaining, CONNECTION_LIMIT.toNanos());
        long waitDeadline = System.nanoTime() + permitted;
        details.put("allowed_ns", permitted);
        var acquired = new CompletableFuture<Lease<Connection>>();
        Thread worker = Thread.startVirtualThread(() -> acquire(dataSource, scope, attempt, details, acquired));
        try {
            Lease<Connection> lease = acquired.get(Math.max(0, waitDeadline - System.nanoTime()), TimeUnit.NANOSECONDS);
            try {
                budget.remaining("jdbc_connection_return", callId);
                return lease;
            } catch (BirdRunBudget.Stopped e) {
                closeLate(lease);
                throw e;
            }
        } catch (TimeoutException e) {
            abandon(acquired, worker, details);
            budget.remaining("jdbc_connection_wait", callId);
            throw remember("connection", new SQLTimeoutException("Connection pool wait expired", e));
        } catch (InterruptedException e) {
            abandon(acquired, worker, details);
            Thread.currentThread().interrupt();
            if (budget.stopped() != null) throw budget.stopped();
            throw remember("connection", new SQLException("Connection pool wait interrupted", e));
        } catch (ExecutionException e) {
            if (e.getCause() instanceof SQLException sql) throw remember("connection", sql);
            if (e.getCause() instanceof RuntimeException runtime) throw runtime;
            throw new SQLException("Connection pool acquisition failed", e.getCause());
        }
    }

    private void acquire(DataSource dataSource, Scope scope, int attempt, Map<String, Object> details,
                         CompletableFuture<Lease<Connection>> acquired) {
        if (acquired.isCancelled()) return;
        String operation = scope == Scope.QUERY ? "jdbc_attempt" : "jdbc_connection";
        try {
            if (scope == Scope.QUERY) requireJdbcSecond(operation, details);
            var activity = budget.start(operation, callId, details);
            Thread waiting = Thread.currentThread();
            budget.cancelOnStop(activity, () -> {
                if (!waiting.isAlive()) return false;
                waiting.interrupt();
                return true;
            });
            try {
                var lease = track(dataSource.getConnection(), Connection::close, Resource.CONNECTION, scope, attempt);
                budget.finish(activity, "acquired", Map.of());
                if (!acquired.complete(lease)) closeLate(lease);
            } catch (SQLException e) {
                budget.finish(activity, "failed", exceptionDetails(e));
                acquired.completeExceptionally(e);
            } catch (RuntimeException e) {
                budget.finish(activity, "failed", Map.of("exception", e.getClass().getSimpleName()));
                acquired.completeExceptionally(e);
            }
        } catch (BirdRunBudget.Stopped refused) {
            acquired.completeExceptionally(refused);
        }
    }

    private void abandon(CompletableFuture<Lease<Connection>> acquired, Thread worker, Map<String, Object> details) {
        if (!acquired.cancel(false) && !acquired.isCompletedExceptionally()) {
            var lease = acquired.getNow(null);
            if (lease != null) Thread.startVirtualThread(() -> closeLate(lease));
        }
        if (worker.isAlive()) {
            worker.interrupt();
            budget.record("jdbc_connection_cancel_signal", callId, details);
        }
        budget.record("jdbc_connection_wait_ended", callId, details);
    }

    private void closeLate(Lease<Connection> lease) {
        try {
            lease.close();
        } catch (SQLException ignored) {
            // The tracked close recorded the error and its resource status.
        }
    }

    @Override
    public Lease<ResultSet> query(Statement statement, String sql, int timeoutSeconds, int maxRows,
                                  Scope scope, int attempt) throws SQLException {
        if (timeoutSeconds < 1) throw new IllegalArgumentException("BIRD Statement timeout must be positive");
        var details = details(scope, attempt);
        String operation = scope == Scope.EXPLAIN ? "jdbc_explain" : "jdbc_statement";
        int seconds = (int) Math.min(timeoutSeconds, TimeUnit.NANOSECONDS.toSeconds(requireJdbcSecond(operation, details)));
        statement.setQueryTimeout(seconds);
        if (maxRows > 0) statement.setMaxRows(maxRows);
        int current = (int) TimeUnit.NANOSECONDS.toSeconds(requireJdbcSecond(operation, details));
        if (current < seconds) {
            seconds = current;
            statement.setQueryTimeout(seconds);
        }
        details.put("timeout_seconds", seconds);
        ResultSet rows = observe(operation, details, () -> statement.executeQuery(sql));
        return track(rows, ResultSet::close, Resource.RESULT_SET, scope, attempt);
    }

    @Override
    public <T> T read(Scope scope, int attempt, SqlCall<T> read) throws SQLException {
        return observe("jdbc_result_read", details(scope, attempt), read);
    }

    private <T> T observe(String operation, Map<String, Object> details, SqlCall<T> call) throws SQLException {
        var activity = budget.start(operation, callId, details);
        try {
            T value = call.call();
            budget.finish(activity, "returned", Map.of("remote_status", "unknown"));
            return value;
        } catch (SQLException e) {
            budget.finish(activity, "failed", exceptionDetails(e));
            throw remember(operation, e);
        } catch (RuntimeException e) {
            budget.finish(activity, "failed", Map.of("exception", e.getClass().getSimpleName(), "remote_status", "unknown"));
            throw e;
        }
    }

    @Override
    public void waitBeforeRetry(int nextAttempt, long millis) throws InterruptedException {
        var details = details(Scope.QUERY, nextAttempt);
        details.put("wait_ms", millis);
        if (budget.remaining("jdbc_retry_wait", callId).toNanos() < Duration.ofMillis(millis).plusSeconds(1).toNanos()) {
            throw budget.reject("jdbc_retry_wait", callId, details, BirdRunBudget.Reason.JDBC_TIME_INSUFFICIENT);
        }
        var activity = budget.start("jdbc_retry_wait", callId, details);
        var stop = budget.stopSignal().toFuture();
        try {
            var stopped = stop.get(millis, TimeUnit.MILLISECONDS);
            budget.record("jdbc_retry_cancel_signal", callId, details);
            budget.finish(activity, "cancelled", Map.of());
            throw stopped;
        } catch (TimeoutException elapsed) {
            budget.finish(activity, "elapsed", Map.of());
        } catch (ExecutionException e) {
            budget.finish(activity, "failed", Map.of());
            throw new IllegalStateException("JDBC retry wait failed", e.getCause());
        } catch (InterruptedException e) {
            budget.finish(activity, "interrupted", Map.of());
            if (budget.stopped() != null) throw budget.stopped();
            throw e;
        } finally {
            stop.cancel(false);
        }
        requireJdbcSecond("jdbc_attempt", details);
    }

    @Override
    public void failure(Scope scope, int attempt, SQLException error, boolean willRetry) {
        var details = details(scope, attempt);
        details.putAll(exceptionDetails(error));
        String phase = error == observedError ? errorPhase : "jdbc_setup_or_close";
        details.put("phase", phase);
        details.put("will_retry", willRetry);
        budget.record("jdbc_failure", callId, details);
        if (!willRetry) {
            finalError = new BirdRunBudget.SqlError(scope.name().toLowerCase(Locale.ROOT) + ":" + phase,
                    error.getSQLState(), error.getErrorCode() == 0 ? null : error.getErrorCode(),
                    error.getClass().getSimpleName());
            finalStatementTimeout = scope == Scope.QUERY && executionTimedOut(error);
        }
    }

    @Override
    public boolean executionTimedOut(SQLException error) {
        return observedError == error && !"connection".equals(errorPhase) && isTimeout(error);
    }

    @Override
    public <T> Lease<T> track(T value, SqlClose<T> close, Resource resource, Scope scope, int attempt) {
        return new Lease<>(value, opened -> {
            var details = details(scope, attempt);
            details.put("resource", resource.name().toLowerCase(Locale.ROOT));
            details.put("status", "unknown");
            try {
                close.close(opened);
                details.put("status", "released");
            } catch (SQLException e) {
                details.put("status", "release_failed");
                details.putAll(exceptionDetails(e));
                throw e;
            } finally {
                budget.record("jdbc_resource", callId, details);
            }
        });
    }

    BirdRunBudget.SqlError finalError() { return finalError; }

    boolean finalStatementTimeout() { return finalStatementTimeout; }

    private long requireJdbcSecond(String operation, Map<String, Object> details) {
        long remaining = budget.remaining(operation, callId).toNanos();
        if (remaining < TimeUnit.SECONDS.toNanos(1)) {
            throw budget.reject(operation, callId, details, BirdRunBudget.Reason.JDBC_TIME_INSUFFICIENT);
        }
        return remaining;
    }

    private SQLException remember(String phase, SQLException error) {
        observedError = error;
        errorPhase = phase;
        return error;
    }

    private static boolean isTimeout(SQLException error) {
        for (Throwable cause : error) {
            if (cause instanceof SQLTimeoutException || cause instanceof SocketTimeoutException) return true;
            if (cause instanceof SQLException sql && ("HYT00".equals(sql.getSQLState())
                    || "HYT01".equals(sql.getSQLState()) || "S1T00".equals(sql.getSQLState())
                    || ("HY000".equals(sql.getSQLState()) && sql.getErrorCode() == 3024))) return true;
        }
        return false;
    }

    private static Map<String, Object> exceptionDetails(SQLException error) {
        return Map.of("exception", error.getClass().getSimpleName(),
                "sql_state", error.getSQLState() == null ? "unknown" : error.getSQLState(),
                "vendor_code", error.getErrorCode() == 0 ? "unknown" : error.getErrorCode(), "remote_status", "unknown");
    }

    private static Map<String, Object> details(Scope scope, int attempt) {
        var details = new LinkedHashMap<String, Object>();
        details.put("scope", scope.name().toLowerCase(Locale.ROOT));
        details.put("attempt", attempt);
        return details;
    }
}
