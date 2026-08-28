import java.util.List;
import java.util.Objects;

/** Order aggregate whose stable order ID defines logical identity. */
public final class Order {
    private final String orderId;
    private final String customer;
    private final List<Line> lines;
    private OrderStatus status;

    public Order(String orderId, String customer, List<Line> lines) {
        this.orderId = Objects.requireNonNull(orderId);
        this.customer = Objects.requireNonNull(customer);
        this.lines = List.copyOf(lines);
        this.status = OrderStatus.NEW;
    }

    public String orderId() {
        return orderId;
    }

    public OrderStatus status() {
        return status;
    }

    public void markPaid() {
        status = OrderStatus.PAID;
    }

    public int totalCents() {
        return lines.stream().mapToInt(Line::subtotalCents).sum();
    }

    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof Order order && orderId.equals(order.orderId);
    }

    @Override
    public int hashCode() {
        return orderId.hashCode();
    }

    @Override
    public String toString() {
        return "Order[id=" + orderId + ", customer=" + customer
                + ", status=" + status + ']';
    }

    /** Line belongs to the Order namespace but needs no enclosing Order. */
    public record Line(String sku, int quantity, int unitPriceCents) {
        public int subtotalCents() {
            return quantity * unitPriceCents;
        }
    }

    /** Summary belongs to one enclosing Order and reads its instance state. */
    public final class Summary {
        public String text() {
            return orderId + ":" + status.code() + ":" + totalCents();
        }
    }
}