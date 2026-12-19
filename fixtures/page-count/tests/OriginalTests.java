public final class OriginalTests {
    public static void main(String[] args) {
        check(0, 10, 0);
        check(20, 10, 2);
        check(21, 10, 3);
        check(1, 10, 1);
    }

    private static void check(int items, int size, int expected) {
        int actual = PageCount.calculate(items, size);
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + ", got " + actual
                    + " for items=" + items + ", size=" + size);
        }
    }
}
