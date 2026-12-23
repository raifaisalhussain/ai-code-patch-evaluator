package org.patch.evaluator;

import java.time.Duration;
import java.util.Objects;

/**
 * Evidence and elapsed times for one evaluation attempt. IDs identify the
 * fixture and candidate; a future experiment runner must supply run metadata.
 * Durations cover individual stages, not total wall-clock experiment time.
 */
public record EvaluationRecord(
        String fixtureId,
        String candidateId,
        StageMeasurement applicability,
        StageMeasurement compilation,
        StageMeasurement originalTests,
        StageMeasurement independentTests
) {
    public EvaluationRecord {
        requireId(fixtureId, "fixtureId");
        requireId(candidateId, "candidateId");
        // Reuse the existing fail-fast ordering rules.
        new PatchEvidence(applicability.outcome(), compilation.outcome(),
                originalTests.outcome(), independentTests.outcome());
    }

    private static void requireId(String id, String name) {
        if (Objects.requireNonNull(id, name).isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
    }

    public PatchEvidence evidence() {
        return new PatchEvidence(applicability.outcome(), compilation.outcome(),
                originalTests.outcome(), independentTests.outcome());
    }

    /** A skipped stage has no measured cost; attempted stages may take zero time. */
    public record StageMeasurement(StageOutcome outcome, Duration elapsed) {
        public StageMeasurement {
            Objects.requireNonNull(outcome, "outcome");
            Objects.requireNonNull(elapsed, "elapsed");
            if (elapsed.isNegative() || (outcome == StageOutcome.NOT_RUN && !elapsed.isZero())) {
                throw new IllegalArgumentException("Invalid elapsed time for " + outcome);
            }
        }
    }
}
