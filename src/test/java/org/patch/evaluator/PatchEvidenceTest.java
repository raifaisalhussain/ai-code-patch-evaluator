package org.patch.evaluator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.patch.evaluator.EvidenceCategory.*;
import static org.patch.evaluator.StageOutcome.*;

class PatchEvidenceTest {
    @Test
    void candidateFailureBeforeIndependentValidationIsRejected() {
        assertEquals(REJECTED, new PatchEvidence(FAILURE, NOT_RUN, NOT_RUN, NOT_RUN).category());
        assertEquals(REJECTED, new PatchEvidence(PASS, FAILURE, NOT_RUN, NOT_RUN).category());
        assertEquals(REJECTED, new PatchEvidence(PASS, PASS, FAILURE, NOT_RUN).category());
    }

    @Test
    void independentFailureContradictsOriginalTestSuccess() {
        assertEquals(INDEPENDENTLY_CONTRADICTED,
                new PatchEvidence(PASS, PASS, PASS, FAILURE).category());
    }

    @Test
    void passingAllStagesSupportsButDoesNotProveCorrectness() {
        assertEquals(SUPPORTED_BY_AVAILABLE_TESTS,
                new PatchEvidence(PASS, PASS, PASS, PASS).category());
    }

    @Test
    void incompleteValidationAndOperationalErrorsAreInconclusive() {
        for (StageOutcome incomplete : new StageOutcome[]{NOT_RUN, TIMEOUT, INFRASTRUCTURE_ERROR, INDETERMINATE}) {
            assertEquals(INCONCLUSIVE,
                    new PatchEvidence(incomplete, NOT_RUN, NOT_RUN, NOT_RUN).category());
            assertEquals(INCONCLUSIVE,
                    new PatchEvidence(PASS, incomplete, NOT_RUN, NOT_RUN).category());
            assertEquals(INCONCLUSIVE,
                    new PatchEvidence(PASS, PASS, incomplete, NOT_RUN).category());
            assertEquals(INCONCLUSIVE,
                    new PatchEvidence(PASS, PASS, PASS, incomplete).category());
        }
    }

    @Test
    void invalidStageOrderingIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new PatchEvidence(FAILURE, PASS, NOT_RUN, NOT_RUN));
        assertThrows(IllegalArgumentException.class,
                () -> new PatchEvidence(PASS, TIMEOUT, PASS, NOT_RUN));
        assertThrows(IllegalArgumentException.class,
                () -> new PatchEvidence(PASS, PASS, NOT_RUN, PASS));
    }

    @Test
    void nullOutcomesAreRejected() {
        assertThrows(NullPointerException.class,
                () -> new PatchEvidence(PASS, PASS, PASS, null));
    }
}
