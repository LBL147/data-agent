package com.pangruixin.llm.mentor.agentx.eval.schema;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EvaluationSamplePolicyTest {

    @Test
    void exposesBoundedDefaultBudget() {
        assertEquals(3, EvaluationSamplePolicy.DEFAULT.maxValuesPerColumn());
        assertEquals(30, EvaluationSamplePolicy.DEFAULT.maxValueCodePoints());
        assertEquals(120, EvaluationSamplePolicy.DEFAULT.maxTotalValues());
        assertEquals(2, EvaluationSamplePolicy.DEFAULT.queryTimeoutSeconds());
    }

    @Test
    void rejectsNonPositiveBudgetValues() {
        assertThrows(IllegalArgumentException.class,
                () -> new EvaluationSamplePolicy(0, 30, 120, 2));
        assertThrows(IllegalArgumentException.class,
                () -> new EvaluationSamplePolicy(3, 0, 120, 2));
        assertThrows(IllegalArgumentException.class,
                () -> new EvaluationSamplePolicy(3, 30, 0, 2));
        assertThrows(IllegalArgumentException.class,
                () -> new EvaluationSamplePolicy(3, 30, 120, 0));
    }
}
