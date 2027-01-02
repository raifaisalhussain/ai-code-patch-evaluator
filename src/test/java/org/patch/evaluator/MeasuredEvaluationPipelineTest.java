package org.patch.evaluator;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.patch.evaluator.EvaluationPipeline.Stage;
import org.patch.evaluator.EvaluationRecord.StageMeasurement;

import static org.junit.jupiter.api.Assertions.*;
import static org.patch.evaluator.StageOutcome.*;

class MeasuredEvaluationPipelineTest {
    private static StageMeasurement measurement(Stage stage, StageOutcome outcome) {
        return new StageMeasurement(outcome, outcome == NOT_RUN
                ? Duration.ZERO : Duration.ofMillis(stage.ordinal() + 1));
    }

    @Test
    void preservesAllMeasurementsInOrder() {
        var calls = new ArrayList<Stage>();
        var result = MeasuredEvaluationPipeline.evaluate("fixture", "candidate", stage -> {
            calls.add(stage);
            return measurement(stage, PASS);
        });
        assertEquals(List.of(Stage.values()), calls);
        assertEquals("fixture", result.fixtureId());
        assertEquals("candidate", result.candidateId());
        assertEquals(calls.stream().map(stage -> measurement(stage, PASS)).toList(),
                measurements(result));
        assertEquals(new PatchEvidence(PASS, PASS, PASS, PASS), result.evidence());
    }

    @Test
    void preservesNonpassingMeasurementsAndZeroesSkippedStages() {
        Stage[] stages = Stage.values();
        for (int stop = 0; stop < stages.length; stop++) {
            Stage stoppedStage = stages[stop];
            for (var outcome : StageOutcome.values()) {
                if (outcome == PASS) continue;
                var calls = new ArrayList<Stage>();
                var result = MeasuredEvaluationPipeline.evaluate("f", "c", stage -> {
                    calls.add(stage);
                    return measurement(stage, stage == stoppedStage ? outcome : PASS);
                });
                assertEquals(Arrays.asList(stages).subList(0, stop + 1), calls);
                var actual = measurements(result);
                for (int i = 0; i < stages.length; i++) {
                    var expected = i < stop ? PASS : i == stop ? outcome : NOT_RUN;
                    assertEquals(measurement(stages[i], expected), actual.get(i));
                }
            }
        }
    }

    @Test
    void validatesIdentifiersBeforeInvokingAdapter() {
        for (String id : new String[]{"", " "}) {
            assertThrows(IllegalArgumentException.class, () ->
                    MeasuredEvaluationPipeline.evaluate(id, "c", stage -> fail("adapter invoked")));
            assertThrows(IllegalArgumentException.class, () ->
                    MeasuredEvaluationPipeline.evaluate("f", id, stage -> fail("adapter invoked")));
        }
        assertThrows(NullPointerException.class, () ->
                MeasuredEvaluationPipeline.evaluate(null, "c", stage -> fail("adapter invoked")));
        assertThrows(NullPointerException.class, () ->
                MeasuredEvaluationPipeline.evaluate("f", null, stage -> fail("adapter invoked")));
    }

    @Test
    void rejectsMissingMeasurementsAndPropagatesUnexpectedExceptions() {
        assertThrows(NullPointerException.class, () -> MeasuredEvaluationPipeline.evaluate("f", "c", null));
        assertThrows(NullPointerException.class, () -> MeasuredEvaluationPipeline.evaluate("f", "c", stage -> null));
        var failure = new IllegalStateException("adapter bug");
        assertSame(failure, assertThrows(IllegalStateException.class, () ->
                MeasuredEvaluationPipeline.evaluate("f", "c", stage -> { throw failure; })));
    }

    private static List<StageMeasurement> measurements(EvaluationRecord result) {
        return List.of(result.applicability(), result.compilation(),
                result.originalTests(), result.independentTests());
    }
}
