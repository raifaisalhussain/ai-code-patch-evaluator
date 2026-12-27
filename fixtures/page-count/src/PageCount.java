/** Page count for a nonnegative item count and strictly positive page size. */
public final class PageCount {
    private PageCount() {}

    public static int calculate(int items, int pageSize) {
        return items / pageSize;
    }
}
