package com.pangruixin.llm.mentor.agentx.eval.schema;

/**
 * Bounds prompt-visible sample collection for one evaluation target.
 */
public record EvaluationSamplePolicy(
        int maxValuesPerColumn,
        int maxValueCodePoints,
        int maxTotalValues,
        int queryTimeoutSeconds) {

    public static final EvaluationSamplePolicy DEFAULT =
            new EvaluationSamplePolicy(3, 30, 120, 2);

    public EvaluationSamplePolicy {
        if (maxValuesPerColumn < 1) {
            throw new IllegalArgumentException("maxValuesPerColumn 必须大于 0");
        }
        if (maxValueCodePoints < 1) {
            throw new IllegalArgumentException("maxValueCodePoints 必须大于 0");
        }
        if (maxTotalValues < 1) {
            throw new IllegalArgumentException("maxTotalValues 必须大于 0");
        }
        if (queryTimeoutSeconds < 1) {
            throw new IllegalArgumentException("queryTimeoutSeconds 必须大于 0");
        }
    }
}
