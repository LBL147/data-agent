package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pangruixin.llm.mentor.agentx.service.JdbcExecution;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.LongSupplier;

/** Per-attempt admission, terminal state and evidence for the isolated BIRD runner. */
final class BirdRunBudget {
    static final Limits S9 = new Limits(Duration.ofSeconds(20), 8, 9, Duration.ofSeconds(15), 3);
    private static final Logger LOG = LoggerFactory.getLogger(BirdRunBudget.class);
    private static final ObjectMapper JSON = new ObjectMapper();

    private final String runId;
    private final Limits limits;
    private final LongSupplier clock;
    private final long started;
    private final long deadline;
    private final Instant startedAt = Instant.now();
    private final Sinks.One<Stopped> stopSignal = Sinks.one();
    private final List<Map<String, Object>> events = new ArrayList<>();
    private final Map<Long, Activity> active = new LinkedHashMap<>();
    private final Map<Activity, BooleanSupplier> cancellations = new LinkedHashMap<>();
    private final Map<String, Integer> counts = new LinkedHashMap<>();
    private int rounds;
    private int lastModelRound = -1;
    private String lastModelPurpose;
    private int modelAttemptInRound;
    private boolean frameworkModelRetriesExhausted;
    private int consecutiveErrors;
    private SqlError previousError;
    private long lastStart;
    private Instant endedAt;
    private long ended;
    private Stopped stopped;
    private Disposable timer;
    private Path traceFile;

    BirdRunBudget(String runId) {
        this(runId, S9, System::nanoTime);
    }

    BirdRunBudget(String runId, Limits limits, LongSupplier clock) {
        this.runId = runId;
        this.limits = limits;
        this.clock = clock;
        this.started = clock.getAsLong();
        this.deadline = started + limits.question().toNanos();
        record("run_start", runId, Map.of("budget_ms", limits.question().toMillis()));
    }

    synchronized void arm() {
        timer = Schedulers.parallel().schedule(() -> stop(Reason.QUESTION_TIMEOUT, runId),
                Math.max(0, deadline - clock.getAsLong()), TimeUnit.NANOSECONDS);
    }

    Limits limits() { return limits; }

    Mono<Stopped> stopSignal() { return stopSignal.asMono(); }

    synchronized Stopped stopped() { return stopped; }

    synchronized Duration remaining(String operation, String callId) {
        return Duration.ofNanos(deadline - admit(operation, callId, Map.of()));
    }

    synchronized Activity start(String operation, String callId, Map<String, ?> details) {
        return begin(operation, callId, details, admit(operation, callId, details));
    }

    synchronized void frameworkRound(long round) {
        if (endedAt == null && round > rounds) {
            rounds = Math.toIntExact(round);
            record("framework_round", runId, Map.of("round", round));
        }
    }

    synchronized ModelCall startModel(String purpose) {
        var details = Map.of("purpose", purpose, "round", rounds);
        long now = admit("model_call", null, details);
        if (counts.getOrDefault("model_call", 0) >= limits.modelCalls()) {
            throw reject("model_call", null, details, Reason.MODEL_CALLS_EXHAUSTED);
        }
        frameworkModelRetriesExhausted = false;
        long available = deadline - now;
        long allowed = Math.min(available, limits.modelRequest().toNanos());
        modelAttemptInRound = rounds == lastModelRound && purpose.equals(lastModelPurpose) ? modelAttemptInRound + 1 : 1;
        lastModelRound = rounds;
        lastModelPurpose = purpose;
        Activity activity = begin("model_call", null,
                Map.of("purpose", purpose, "round", rounds, "allowed_ns", allowed,
                        "deadline_elapsed_ns", now - started + allowed,
                        "call_number", counts.getOrDefault("model_call", 0) + 1,
                        "attempt_in_round", modelAttemptInRound), now);
        Reason timeout = allowed == available ? Reason.QUESTION_TIMEOUT : Reason.MODEL_TIMEOUT;
        return new ModelCall(activity, now + allowed, timeout);
    }

    synchronized Activity startHttp(ModelCall model, String requestId) {
        var details = Map.of("model_call_id", model.activity().id());
        long now = admit("http_send", requestId, details);
        if (model.deadline() - now <= 0) {
            throw reject("http_send", requestId, details, model.timeoutReason());
        }
        return begin("http_send", requestId, details, now);
    }

    synchronized void httpSent(Activity request) {
        counts.merge("http_sent", 1, Integer::sum);
        record("http_sent", request.id(), Map.of("start_sequence", request.sequence()));
    }

    synchronized void frameworkModelError(String phase, int retryAttempt, boolean willRetry) {
        if (endedAt == null) frameworkModelRetriesExhausted = !willRetry;
        record("framework_model_error", runId, Map.of("phase", phase, "retry_attempt", retryAttempt,
                "will_retry", willRetry));
    }

    synchronized boolean frameworkModelRetriesExhausted() { return frameworkModelRetriesExhausted; }

    synchronized Duration modelRemaining(ModelCall call) {
        long now = admit("model_wait", call.activity().id(), Map.of());
        long remaining = call.deadline() - now;
        if (remaining <= 0) throw stop(call.timeoutReason(), call.activity().id());
        return Duration.ofNanos(remaining);
    }

    synchronized void finish(Activity activity, String outcome, Map<String, ?> details) {
        if (active.remove(activity.sequence()) == null) return;
        cancellations.remove(activity);
        var data = new LinkedHashMap<String, Object>();
        data.putAll(details);
        data.put("outcome", outcome);
        data.put("start_sequence", activity.sequence());
        data.put("duration_ns", clock.getAsLong() - activity.started());
        record(activity.operation() + "_end", activity.id(), data);
    }

    synchronized void countSqlResult(String callId, SqlError failure) {
        countSqlResult(callId, failure, false);
    }

    synchronized void countSqlResult(String callId, SqlError failure, boolean timedOut) {
        if (endedAt != null) return;
        if (failure == null) {
            previousError = null;
            consecutiveErrors = 0;
            record("sql_result", callId, Map.of("outcome", "success", "consecutive_errors", 0));
            return;
        }
        consecutiveErrors = failure.equals(previousError) ? consecutiveErrors + 1 : 1;
        previousError = failure;
        record("sql_result", callId, Map.of("outcome", "failure", "error", failure,
                "consecutive_errors", consecutiveErrors));
        if (timedOut) stop(Reason.SQL_TIMEOUT, callId);
        else if (consecutiveErrors >= limits.consecutiveErrors()) stop(Reason.REPEATED_SQL_ERROR, callId);
    }

    synchronized Stopped reject(String operation, String id, Map<String, ?> details, Reason reason) {
        String rejectedId = id == null ? operation + "-" + (events.size() + 1L) : id;
        var rejection = new LinkedHashMap<String, Object>();
        rejection.putAll(details);
        rejection.put("reason", reason.code());
        record(operation + "_rejected", rejectedId, rejection);
        return stop(reason, rejectedId);
    }

    synchronized void complete(String status) {
        admit("answer", runId, Map.of());
        closeAdmission();
        record("answer_terminal", runId, Map.of("status", status));
    }

    synchronized Stopped stop(Reason reason, String callId) {
        if (stopped != null) return stopped;
        if (endedAt != null) return new Stopped(Reason.ANSWER_FINISHED, callId);
        stopped = new Stopped(reason, callId);
        closeAdmission();
        record("stop", callId, Map.of("reason", reason.code(), "last_start_sequence", lastStart,
                "active", activeActivities()));
        cancellations.forEach(this::cancel);
        Stopped failure = stopped;
        Thread.startVirtualThread(() -> stopSignal.tryEmitValue(failure));
        return stopped;
    }

    synchronized void cancelOnStop(Activity activity, BooleanSupplier action) {
        if (!active.containsKey(activity.sequence())) return;
        if (stopped == null) cancellations.put(activity, action);
        else cancel(activity, action);
    }

    synchronized void record(String event, String id, Map<String, ?> details) {
        recordAt(event, id, details, clock.getAsLong());
    }

    private void recordAt(String event, String id, Map<String, ?> details, long time) {
        var row = new LinkedHashMap<String, Object>();
        row.put("sequence", (long) events.size() + 1);
        row.put("run_id", runId);
        row.put("event", event);
        row.put("call_id", id);
        row.put("at", Instant.now().toString());
        row.put("elapsed_ns", time - started);
        row.putAll(details);
        events.add(row);
        if (traceFile != null) {
            try {
                Files.writeString(traceFile, JSON.writeValueAsString(row) + "\n", StandardOpenOption.APPEND);
            } catch (IOException e) {
                LOG.warn("Could not append BIRD evidence for run {} at event {}", runId, row.get("sequence"), e);
            }
        }
    }

    synchronized void writeTrace(Path file) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            for (var event : events) {
                writer.write(JSON.writeValueAsString(event));
                writer.newLine();
            }
        }
        traceFile = file;
    }

    synchronized List<Map<String, Object>> events() { return List.copyOf(events); }

    synchronized Map<String, Integer> counts() { return Map.copyOf(counts); }

    synchronized List<Map<String, Object>> activeActivities() {
        return active.values().stream().map(a -> Map.<String, Object>of("operation", a.operation(),
                "call_id", a.id(), "start_sequence", a.sequence())).toList();
    }

    String startedAt() { return startedAt.toString(); }

    synchronized String endedAt() { return endedAt.toString(); }

    synchronized long durationNanos() { return ended - started; }

    synchronized long cleanupNanos() { return clock.getAsLong() - ended; }

    private long admit(String operation, String id, Map<String, ?> details) {
        long now = clock.getAsLong();
        if (endedAt != null) {
            throw reject(operation, id, details, stopped == null ? Reason.ANSWER_FINISHED : stopped.reason());
        }
        if (deadline - now <= 0) throw reject(operation, id, details, Reason.QUESTION_TIMEOUT);
        return now;
    }

    private Activity begin(String operation, String id, Map<String, ?> details, long now) {
        long sequence = events.size() + 1L;
        Activity activity = new Activity(sequence, operation, id == null ? operation + "-" + sequence : id, now);
        active.put(sequence, activity);
        counts.merge(operation, 1, Integer::sum);
        lastStart = sequence;
        recordAt(operation + "_start", activity.id(), details, now);
        return activity;
    }

    private void closeAdmission() {
        ended = clock.getAsLong();
        endedAt = Instant.now();
        if (timer != null) timer.dispose();
    }

    private void cancel(Activity activity, BooleanSupplier action) {
        record("cancel_requested", activity.id(), Map.of("operation", activity.operation()));
        Thread.startVirtualThread(() -> {
            try {
                boolean delivered = action.getAsBoolean();
                record("cancel_result", activity.id(), Map.of("operation", activity.operation(),
                        "status", delivered ? "signal_sent" : "no_active_handle"));
            } catch (RuntimeException e) {
                record("cancel_result", activity.id(), Map.of("operation", activity.operation(),
                        "status", "failed", "exception", e.getClass().getSimpleName()));
            }
        });
    }

    enum Reason {
        QUESTION_TIMEOUT, MODEL_CALLS_EXHAUSTED, MODEL_RETRIES_EXHAUSTED, MODEL_TIMEOUT, MODEL_READ_TIMEOUT,
        JDBC_TIME_INSUFFICIENT, SQL_TIMEOUT, REPEATED_SQL_ERROR, RUN_FAILED, ANSWER_FINISHED;

        String code() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    record Limits(Duration question, int maxRounds, int modelCalls, Duration modelRequest, int consecutiveErrors) {}

    record Activity(long sequence, String operation, String id, long started) {}

    record ModelCall(Activity activity, long deadline, Reason timeoutReason) {}

    record SqlError(String stage, String sqlState, Integer vendorCode, String reason) {}

    static final class Stopped extends JdbcExecution.Aborted {
        private final Reason reason;
        private final String callId;

        Stopped(Reason reason, String callId) {
            super(reason.code());
            this.reason = reason;
            this.callId = callId;
        }

        Reason reason() { return reason; }
        String callId() { return callId; }
    }
}
