package org.patch.evaluator;

import java.time.Duration;
import java.util.EnumMap;
import java.util.Objects;
import java.util.function.Function;

import org.patch.evaluator.EvaluationPipeline.Stage;
import org.patch.evaluator.EvaluationRecord.StageMeasurement;

/**
 * Collects adapter-supplied stage timings while reusing the fail-fast pipeline.
 * The adapter owns measurement, isolation and outcome classification; this
 * class neither executes commands nor establishes patch correctness.
 */
public final class MeasuredEvaluationPipeline {
    private static final StageMeasurement SKIPPED =
            new StageMeasurement(StageOutcome.NOT_RUN, Duration.ZERO);

    private MeasuredEvaluationPipeline() {}

    public static EvaluationRecord evaluate(String fixtureId, String candidateId,
                                            Function<Stage, StageMeasurement> adapter) {
        Objects.requireNonNull(adapter, "adapter");
        // Validate identifiers before the adapter can execute any work.
        var empty = new EvaluationRecord(fixtureId, candidateId, SKIPPED, SKIPPED, SKIPPED, SKIPPED);
        var measurements = new EnumMap<Stage, StageMeasurement>(Stage.class);
        EvaluationPipeline.evaluate(stage -> {
            var measurement = Objects.requireNonNull(adapter.apply(stage), "Missing measurement for " + stage);
            measurements.put(stage, measurement);
            return measurement.outcome();
        });
        return new EvaluationRecord(empty.fixtureId(), empty.candidateId(),
                measurements.getOrDefault(Stage.APPLY, SKIPPED),
                measurements.getOrDefault(Stage.COMPILE, SKIPPED),
                measurements.getOrDefault(Stage.ORIGINAL_TESTS, SKIPPED),
                measurements.getOrDefault(Stage.INDEPENDENT_TESTS, SKIPPED));
    }
}
