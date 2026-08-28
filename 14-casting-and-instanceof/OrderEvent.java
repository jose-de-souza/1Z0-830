/** Supplies common identity for concrete commerce events. */
public class OrderEvent {
    private final String orderId;

    public OrderEvent(String orderId) {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("order id must not be blank");
        }
        this.orderId = orderId;
    }

    public final String orderId() {
        return orderId;
    }

    public String eventName() {
        return "order event";
    }
}