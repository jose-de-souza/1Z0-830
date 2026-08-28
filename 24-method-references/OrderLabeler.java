/** Adds a configured source label to imported orders. */
public final class OrderLabeler {
    private final String source;

    public OrderLabeler(String source) {
        this.source = source;
    }

    public String label(String summary) {
        return "[" + source + "] " + summary;
    }
}