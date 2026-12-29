package org.patch.evaluator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrustedProcessRunnerTest {
    @TempDir Path directory;
    private static final Duration NORMAL_TIMEOUT = Duration.ofSeconds(10);

    private static List<String> command(String mode) throws Exception {
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classes = Path.of(TrustedProcessRunnerTest.class.getProtectionDomain()
                .getCodeSource().getLocation().toURI()).toString();
        return List.of(java, "-cp", classes, Child.class.getName(), mode);
    }

    @Test
    void preservesExitCodesAndClosesStdin() throws Exception {
        var success = TrustedProcessRunner.run(command("eof"), directory, NORMAL_TIMEOUT);
        assertEquals(0, success.exitCode().orElseThrow());
        assertFalse(success.timedOut());
        assertFalse(success.elapsed().isNegative());
        var failure = TrustedProcessRunner.run(command("nonzero"), directory, NORMAL_TIMEOUT);
        assertEquals(7, failure.exitCode().orElseThrow());
        assertFalse(failure.timedOut());
    }

    @Test
    void reportsTimeoutWithoutAnExitCode() throws Exception {
        var result = TrustedProcessRunner.run(command("sleep"), directory, Duration.ofMillis(100));
        assertTrue(result.timedOut());
        assertTrue(result.exitCode().isEmpty());
        assertTrue(result.elapsed().compareTo(Duration.ofMillis(100)) >= 0);
    }

    @Test
    void separatesLaunchErrorsAndInvalidArguments() {
        assertThrows(IOException.class, () -> TrustedProcessRunner.run(
                List.of(directory.resolve("missing-executable").toString()), directory, NORMAL_TIMEOUT));
        assertThrows(IllegalArgumentException.class, () -> TrustedProcessRunner.run(
                List.of(), directory, NORMAL_TIMEOUT));
        assertThrows(IllegalArgumentException.class, () -> TrustedProcessRunner.run(
                List.of("unused"), directory, Duration.ZERO));
        assertThrows(IllegalArgumentException.class, () -> TrustedProcessRunner.run(
                List.of("unused"), directory, Duration.ofNanos(-1)));
        assertThrows(ArithmeticException.class, () -> TrustedProcessRunner.run(
                List.of("unused"), directory, Duration.ofSeconds(Long.MAX_VALUE)));
    }

    public static class Child {
        public static void main(String[] args) throws Exception {
            switch (args[0]) {
                case "eof" -> System.exit(System.in.read() == -1 ? 0 : 8);
                case "nonzero" -> System.exit(7);
                case "sleep" -> Thread.sleep(30_000);
                default -> throw new IllegalArgumentException(args[0]);
            }
        }
    }
}
