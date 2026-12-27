package org.patch.evaluator;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.patch.evaluator.EvaluationPipeline.Stage;
import static org.patch.evaluator.StageOutcome.*;

class EvaluationPipelineTest {
    @Test
    void runsAllStagesInOrderWhenTheyPass() {
        List<Stage> calls = new ArrayList<>();
        PatchEvidence evidence = EvaluationPipeline.evaluate(stage -> {
            calls.add(stage);
            return PASS;
        });
        assertEquals(List.of(Stage.APPLY, Stage.COMPILE, Stage.ORIGINAL_TESTS,
                Stage.INDEPENDENT_TESTS), calls);
        assertEquals(new PatchEvidence(PASS, PASS, PASS, PASS), evidence);
    }

    @Test
    void stopsAtEveryNonPassingOutcome() {
        Stage[] stages = Stage.values();
        for (int stop = 0; stop < stages.length; stop++) {
            Stage stoppedStage = stages[stop];
            for (StageOutcome outcome : StageOutcome.values()) {
                if (outcome == PASS) continue;
                List<Stage> calls = new ArrayList<>();
                PatchEvidence evidence = EvaluationPipeline.evaluate(stage -> {
                    calls.add(stage);
                    return stage == stoppedStage ? outcome : PASS;
                });
                assertEquals(Arrays.asList(stages).subList(0, stop + 1), calls);
                StageOutcome[] expected = new StageOutcome[stages.length];
                Arrays.fill(expected, NOT_RUN);
                Arrays.fill(expected, 0, stop, PASS);
                expected[stop] = outcome;
                assertEquals(new PatchEvidence(expected[0], expected[1], expected[2], expected[3]),
                        evidence);
            }
        }
    }

    @Test
    void rejectsMissingAdapterOrOutcome() {
        assertThrows(NullPointerException.class, () -> EvaluationPipeline.evaluate(null));
        assertThrows(NullPointerException.class, () -> EvaluationPipeline.evaluate(stage -> null));
    }

    @Test
    void propagatesUnexpectedAdapterFailure() {
        var failure = new IllegalStateException("adapter bug");
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> EvaluationPipeline.evaluate(stage -> { throw failure; })));
    }
}
