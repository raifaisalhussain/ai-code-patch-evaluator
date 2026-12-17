package org.patch.evaluator;

import java.util.Objects;

/**
 * Outcomes for an ordered, fail-fast evaluation of one candidate.
 * Independent validation must use a reliable oracle: an observed difference
 * without such an oracle is incomplete evidence, not a candidate failure.
 */
public record PatchEvidence(
        StageOutcome applicability,
        StageOutcome compilation,
        StageOutcome originalTests,
        StageOutcome independentTests
) {
    public PatchEvidence {
        Objects.requireNonNull(applicability, "applicability");
        Objects.requireNonNull(compilation, "compilation");
        Objects.requireNonNull(originalTests, "originalTests");
        Objects.requireNonNull(independentTests, "independentTests");

        requirePreviousPass(applicability, compilation);
        requirePreviousPass(compilation, originalTests);
        requirePreviousPass(originalTests, independentTests);
    }

    private static void requirePreviousPass(StageOutcome previous, StageOutcome next) {
        if (previous != StageOutcome.PASS && next != StageOutcome.NOT_RUN) {
            throw new IllegalArgumentException("A stage cannot run before its predecessor passes");
        }
    }

    public EvidenceCategory category() {
        if (applicability == StageOutcome.FAILURE
                || compilation == StageOutcome.FAILURE
                || originalTests == StageOutcome.FAILURE) {
            return EvidenceCategory.REJECTED;
        }
        if (independentTests == StageOutcome.FAILURE) {
            return EvidenceCategory.INDEPENDENTLY_CONTRADICTED;
        }
        if (independentTests == StageOutcome.PASS) {
            return EvidenceCategory.SUPPORTED_BY_AVAILABLE_TESTS;
        }
        return EvidenceCategory.INCONCLUSIVE;
    }
}
