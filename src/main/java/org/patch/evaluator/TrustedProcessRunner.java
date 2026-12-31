package org.patch.evaluator;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.OptionalInt;
import java.util.concurrent.TimeUnit;

/**
 * Runs a trusted command with closed stdin and discarded stdout/stderr.
 * No shell is inserted. This is not a sandbox: the environment is inherited,
 * and only the direct child is managed. Do not use for untrusted patches.
 */
public final class TrustedProcessRunner {
    private TrustedProcessRunner() {}

    /** Empty exit code means the execution wait timed out and the child was killed. */
    public record Result(OptionalInt exitCode, Duration elapsed) {
        public Result {
            Objects.requireNonNull(exitCode, "exitCode");
            Objects.requireNonNull(elapsed, "elapsed");
            if (elapsed.isNegative()) throw new IllegalArgumentException("Negative elapsed time");
        }

        public boolean timedOut() {
            return exitCode.isEmpty();
        }
    }

    /**
     * Timeout bounds the execution wait, not process creation or cleanup.
     * Launch/cleanup errors and interruptions propagate; nonzero exits are
     * not classified as candidate failures without a stage-specific oracle.
     */
    public static Result run(List<String> command, Path directory, Duration timeout)
            throws IOException, InterruptedException {
        List<String> arguments = List.copyOf(command);
        Objects.requireNonNull(directory, "directory");
        Objects.requireNonNull(timeout, "timeout");
        if (arguments.isEmpty() || timeout.isZero() || timeout.isNegative()) {
            throw new IllegalArgumentException("A command and positive timeout are required");
        }
        long nanos = timeout.toNanos(); // Reject unrepresentable timeouts before launch.
        long start = System.nanoTime();
        Process child = new ProcessBuilder(arguments)
                .directory(directory.toFile())
                .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start();
        try {
            child.getOutputStream().close();
            if (child.waitFor(nanos, TimeUnit.NANOSECONDS)) {
                return result(OptionalInt.of(child.exitValue()), start);
            }
            child.destroyForcibly();
            if (!child.waitFor(5, TimeUnit.SECONDS)) {
                throw new IOException("Timed-out child did not terminate");
            }
            return result(OptionalInt.empty(), start);
        } finally {
            if (child.isAlive()) child.destroyForcibly();
        }
    }

    private static Result result(OptionalInt exitCode, long start) {
        return new Result(exitCode, Duration.ofNanos(System.nanoTime() - start));
    }
}
