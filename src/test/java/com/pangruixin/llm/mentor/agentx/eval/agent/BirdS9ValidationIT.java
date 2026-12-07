package com.pangruixin.llm.mentor.agentx.eval.agent;

import com.pangruixin.llm.mentor.agentx.eval.targets.EvaluationTargetRegistry;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Explicit Step 3 fixture. The verdict comes from the real run and peer evidence. */
class BirdS9ValidationIT {
    private static final String SKIPPED_AT_ROUND_LIMIT = "Agent maximum rounds reached. Tool execution skipped.";

    @Test
    void runFixture() throws Exception {
        int question = Integer.parseInt(System.getProperty("bird.question"));
        Path run = Path.of(System.getProperty("bird.s9.output"));
        String resume = System.getProperty("bird.resumeFrom");
        // Leave JDBC/class-loading warmup outside the fixture's wall-clock coordination marker.
        BirdSingleQuestionIT.JSON.getFactory();
        BirdRunBudget.S9.question();
        Sinks.one();
        System.out.println("S9_JDBC_DRIVER=" + com.mysql.cj.jdbc.Driver.class.getProtectionDomain().getCodeSource().getLocation());
        System.out.println("S9_FIXTURE_RUN_ENTERED_MS=" + System.currentTimeMillis());
        if (Boolean.getBoolean("bird.s9.queueForceFinal")) {
            var admissionObserved = new CountDownLatch(1);
            try (var ignored = Mockito.mockStatic(BirdEvaluationAgentRealModelSmokeTest.class, call -> {
                Object actual = call.callRealMethod();
                if (call.getMethod().getName().equals("deepSeekChatModel") && call.getArguments().length == 4
                        && call.getArgument(3) instanceof BirdRunBudget budget) {
                    return queuedForceFinal((ChatModel) actual, budget, admissionObserved);
                }
                return actual;
            })) {
                BirdSingleQuestionIT.runS9Question(question, run, EvaluationTargetRegistry::fromEnvironment, null);
                System.out.println("S9_QUEUED_ADMISSION_OBSERVED=" + admissionObserved.await(4, TimeUnit.SECONDS));
            }
        } else {
            BirdSingleQuestionIT.runS9Question(question, run, EvaluationTargetRegistry::fromEnvironment,
                    resume == null ? null : Path.of(resume));
        }
        long observeMillis = Long.getLong("bird.s9.observeMillis", 0L);
        if (observeMillis > 0) Thread.sleep(observeMillis);
        if (Boolean.getBoolean("bird.s9.assertDisconnect")) assertDisconnectsReachJdbcRetry(run);
    }

    private static void assertDisconnectsReachJdbcRetry(Path run) throws Exception {
        var retries = new ArrayList<Integer>();
        for (String line : Files.readAllLines(run.resolve("trace.jsonl"))) {
            var row = BirdSingleQuestionIT.JSON.readTree(line);
            if ("jdbc_failure".equals(row.path("event").asText()) && "query".equals(row.path("scope").asText())
                    && row.path("sql_state").asText().startsWith("08") && row.path("will_retry").asBoolean()) {
                retries.add(row.path("attempt").asInt());
            }
        }
        assertEquals(List.of(1, 2), retries, "Both fixture disconnects must reach the existing retry path as SQLState 08xxx");
    }

    private static ChatModel queuedForceFinal(ChatModel delegate, BirdRunBudget budget, CountDownLatch admissionObserved) {
        return new ChatModel() {
            @Override public ChatOptions getDefaultOptions() { return delegate.getDefaultOptions(); }
            @Override public ChatResponse call(Prompt prompt) { return delegate.call(prompt); }

            @Override
            public Flux<ChatResponse> stream(Prompt prompt) {
                if (prompt.getInstructions().stream().noneMatch(message -> message instanceof ToolResponseMessage response
                        && response.getResponses().stream().anyMatch(item -> SKIPPED_AT_ROUND_LIMIT.equals(item.responseData())))) {
                    return delegate.stream(prompt);
                }
                return Flux.defer(() -> {
                    budget.record("fixture_force_final_queued", null, Map.of("condition", "wait_for_real_question_deadline"));
                    var output = Sinks.many().unicast().<ChatResponse>onBackpressureBuffer();
                    // Deliver the already queued invocation to the real model entrance even if the outer subscriber ends.
                    Thread.startVirtualThread(() -> {
                        try {
                            budget.stopSignal().block(Duration.ofSeconds(23));
                            budget.record("fixture_force_final_released", null, Map.of());
                            delegate.stream(prompt).doFinally(ignored -> admissionObserved.countDown())
                                    .subscribe(output::tryEmitNext, output::tryEmitError, output::tryEmitComplete);
                        } catch (RuntimeException e) {
                            output.tryEmitError(e);
                            admissionObserved.countDown();
                        }
                    });
                    return output.asFlux();
                });
            }
        };
    }
}
