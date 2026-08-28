/** Represents a completed checkout with nested record values. */
public record CheckoutAccepted(String orderId, CustomerRef customer, Money total)
        implements CheckoutOutcome {
    public CheckoutAccepted {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("order id must not be blank");
        }
        if (customer == null || total == null) {
            throw new IllegalArgumentException("customer and total must not be null");
        }
    }
}