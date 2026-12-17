package org.patch.evaluator;

/**
 * Outcome of a single sequential evaluation stage.
 * FAILURE is a candidate-specific failure, not a runner or oracle error.
 */
public enum StageOutcome {
    PASS,
    FAILURE,
    TIMEOUT,
    INFRASTRUCTURE_ERROR,
    /** A stage ran, but the available evidence cannot establish an outcome. */
    INDETERMINATE,
    NOT_RUN
}
