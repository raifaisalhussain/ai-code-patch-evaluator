package org.patch.evaluator;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.patch.evaluator.EvaluationRecord.StageMeasurement;

import static org.junit.jupiter.api.Assertions.*;
import static org.patch.evaluator.StageOutcome.*;
import static org.patch.evaluator.EvidenceCategory.*;

class EvaluationRecordTest {
    private static StageMeasurement measurement(StageOutcome outcome, long millis) {
        return new StageMeasurement(outcome, Duration.ofMillis(millis));
    }

    private static final StageMeasurement PASSED = measurement(PASS, 1);
    private static final StageMeasurement SKIPPED = measurement(NOT_RUN, 0);

    @Test
    void preservesIndependentFailureAndElapsedTime() {
        var result = new EvaluationRecord("page-count", "overflow-prone",
                PASSED, PASSED, PASSED, measurement(FAILURE, 2));
        assertEquals(INDEPENDENTLY_CONTRADICTED, result.evidence().category());
        assertEquals(Duration.ofMillis(2), result.independentTests().elapsed());
    }

    @Test
    void timeoutRemainsInconclusive() {
        var result = new EvaluationRecord("page-count", "candidate",
                PASSED, measurement(TIMEOUT, 2), SKIPPED, SKIPPED);
        assertEquals(INCONCLUSIVE, result.evidence().category());
    }

    @Test
    void rejectsInvalidDurations() {
        assertThrows(IllegalArgumentException.class, () -> measurement(PASS, -1));
        assertThrows(IllegalArgumentException.class, () -> measurement(NOT_RUN, 1));
        assertEquals(Duration.ZERO, measurement(PASS, 0).elapsed());
    }

    @Test
    void rejectsInvalidIdentifiersAndStageOrdering() {
        assertThrows(IllegalArgumentException.class, () -> new EvaluationRecord(
                " ", "candidate", PASSED, PASSED, PASSED, PASSED));
        assertThrows(IllegalArgumentException.class, () -> new EvaluationRecord(
                "fixture", "", PASSED, PASSED, PASSED, PASSED));
        assertThrows(IllegalArgumentException.class, () -> new EvaluationRecord(
                "fixture", "candidate", measurement(FAILURE, 1), PASSED, SKIPPED, SKIPPED));
    }
}
