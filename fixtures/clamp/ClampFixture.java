/**
 * Synthetic fixture: clamp a value to [0, 100].
 * Run: java ClampFixture.java buggy|partial|fixed original|independent
 * Each invocation checks one candidate against one suite.
 */
public class ClampFixture {
    static int clamp(String candidate, int value) {
        return switch (candidate) {
            case "buggy" -> Math.min(value, 100);
            case "partial" -> Math.max(0, value);
            case "fixed" -> Math.max(0, Math.min(value, 100));
            default -> throw new IllegalArgumentException("Unknown candidate: " + candidate);
        };
    }

    static void check(String candidate, int input, int expected) {
        int actual = clamp(candidate, input);
        if (actual != expected) {
            throw new AssertionError("input=" + input + ", expected=" + expected + ", actual=" + actual);
        }
    }

    public static void main(String[] args) {
        if (args.length != 2) throw new IllegalArgumentException("Expected candidate and suite");
        switch (args[1]) {
            case "original" -> {
                check(args[0], -1, 0);
                check(args[0], 50, 50);
            }
            case "independent" -> {
                check(args[0], 101, 100);
                check(args[0], 100, 100);
                check(args[0], 0, 0);
            }
            default -> throw new IllegalArgumentException("Unknown suite: " + args[1]);
        }
    }
}
