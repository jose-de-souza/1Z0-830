/** Represents a checkout rejected for a structured reason. */
public record CheckoutRejected(String cartId, RejectionReason reason)
        implements CheckoutOutcome {
    public CheckoutRejected {
        if (cartId == null || cartId.isBlank() || reason == null) {
            throw new IllegalArgumentException("cart id and reason are required");
        }
    }
}