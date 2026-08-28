import java.util.List;

/** Immutable order used as a safe stream source. */
public record SalesOrder(
        String orderId, String region, boolean expedited, List<OrderLine> lines) {
    public SalesOrder {
        lines = List.copyOf(lines);
    }

    public int revenueCents() {
        return lines.stream().mapToInt(OrderLine::revenueCents).sum();
    }
}