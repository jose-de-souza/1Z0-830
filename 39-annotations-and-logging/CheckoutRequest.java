/** Input accepted by the checkout processor. */
public record CheckoutRequest(String orderId, int subtotalCents) {
    public CheckoutRequest {
        if (orderId == null || orderId.isBlank()) {
            throw new IllegalArgumentException("orderId must not be blank");
        }
        if (subtotalCents < 0) {
            throw new IllegalArgumentException("subtotalCents must not be negative");
        }
    }
}