public final class IndependentTests {
    public static void main(String[] args) {
        check(Integer.MAX_VALUE, 2, 1_073_741_824);
        check(Integer.MAX_VALUE, Integer.MAX_VALUE, 1);
        check(Integer.MAX_VALUE - 1, Integer.MAX_VALUE, 1);
        check(Integer.MAX_VALUE, 1, Integer.MAX_VALUE);
        check(0, Integer.MAX_VALUE, 0);
    }

    private static void check(int items, int size, int expected) {
        int actual = PageCount.calculate(items, size);
        if (actual != expected) {
            throw new AssertionError("Expected " + expected + ", got " + actual
                    + " for items=" + items + ", size=" + size);
        }
    }
}
