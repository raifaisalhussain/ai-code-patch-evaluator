package org.patch.evaluator;

import java.util.Objects;
import java.util.function.Function;

/**
 * Orchestrates one candidate's stages without executing processes itself.
 * The supplied adapter owns workspace isolation, timeouts and interpretation
 * of command results. Expected operational failures must be returned as
 * outcomes; unexpected adapter exceptions propagate rather than masquerading
 * as candidate failures. This class is not a security boundary.
 */
public final class EvaluationPipeline {
    private EvaluationPipeline() {}

    public enum Stage {
        APPLY, COMPILE, ORIGINAL_TESTS, INDEPENDENT_TESTS
    }

    public static PatchEvidence evaluate(Function<Stage, StageOutcome> adapter) {
        Objects.requireNonNull(adapter, "adapter");
        StageOutcome apply = run(adapter, Stage.APPLY);
        StageOutcome compile = afterPass(adapter, apply, Stage.COMPILE);
        StageOutcome original = afterPass(adapter, compile, Stage.ORIGINAL_TESTS);
        StageOutcome independent = afterPass(adapter, original, Stage.INDEPENDENT_TESTS);
        return new PatchEvidence(apply, compile, original, independent);
    }

    private static StageOutcome afterPass(Function<Stage, StageOutcome> adapter,
                                          StageOutcome previous, Stage stage) {
        return previous == StageOutcome.PASS ? run(adapter, stage) : StageOutcome.NOT_RUN;
    }

    private static StageOutcome run(Function<Stage, StageOutcome> adapter, Stage stage) {
        return Objects.requireNonNull(adapter.apply(stage), "Missing outcome for " + stage);
    }
}
