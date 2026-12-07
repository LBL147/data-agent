package com.pangruixin.llm.mentor.agentx.eval.agent;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static com.pangruixin.llm.mentor.agentx.eval.agent.BirdRunBudget.Reason.*;
import static org.junit.jupiter.api.Assertions.*;

class BirdRunBudgetTest {
    private final AtomicLong clock = new AtomicLong();
    private final BirdRunBudget budget = new BirdRunBudget("test", BirdRunBudget.S9, clock::get);

    @Test
    void modelUsesFixedRequestDeadlineClampedToQuestionAndRechecksHttpAdmission() {
        var first = budget.startModel("round");
        assertEquals(Duration.ofSeconds(15).toNanos(), first.deadline());
        clock.set(Duration.ofSeconds(17).toNanos());
        var last = budget.startModel("forceFinalStream");
        assertEquals(Duration.ofSeconds(20).toNanos(), last.deadline());
        clock.set(last.deadline());
        var refusal = assertThrows(BirdRunBudget.Stopped.class, () -> budget.startHttp(last, "http"));
        assertEquals(QUESTION_TIMEOUT, refusal.reason());
        assertFalse(budget.counts().containsKey("http_send"));
    }

    @Test
    void ninthCallCanFinishAndNextCallIsRefusedWithoutReplacingFirstCause() {
        for (int index = 0; index < 9; index++) {
            var call = budget.startModel("round");
            budget.finish(call.activity(), "completed", Map.of());
        }
        assertNull(budget.stopped());
        var refusal = assertThrows(BirdRunBudget.Stopped.class, () -> budget.startModel("forceFinalStream"));
        assertEquals(MODEL_CALLS_EXHAUSTED, refusal.reason());
        assertEquals(9, budget.counts().get("model_call"));
        assertSame(refusal, budget.stop(QUESTION_TIMEOUT, "timer"));
        assertSame(refusal, assertThrows(BirdRunBudget.Stopped.class, () -> budget.start("tool", "late", Map.of())));
        assertFalse(budget.counts().containsKey("tool"));
    }

    @Test
    void changesOfErrorGroupAndSuccessResetTheConsecutiveCount() {
        var guard = new BirdRunBudget.SqlError("guard", null, null, "syntax");
        var jdbc = new BirdRunBudget.SqlError("query", "42S22", 1054, "schema");
        budget.countSqlResult("a1", guard);
        budget.countSqlResult("a2", guard);
        budget.countSqlResult("b1", jdbc);
        budget.countSqlResult("b2", jdbc);
        budget.countSqlResult("ok", null);
        budget.countSqlResult("b3", jdbc);
        budget.countSqlResult("b4", jdbc);
        assertNull(budget.stopped());
        budget.countSqlResult("b5", jdbc);
        assertEquals(REPEATED_SQL_ERROR, budget.stopped().reason());
        assertEquals("b5", budget.stopped().callId());
        assertEquals(List.of(1, 2, 1, 2, 0, 1, 2, 3), budget.events().stream()
                .filter(event -> "sql_result".equals(event.get("event")))
                .map(event -> event.get("consecutive_errors")).toList());
    }
}
