/** Leaves review specializations open beyond the sealed hierarchy's direct subtype. */
public non-sealed class CheckoutReview implements CheckoutOutcome {
    private final String cartId;
    private final String queue;

    public CheckoutReview(String cartId, String queue) {
        if (cartId == null || cartId.isBlank() || queue == null || queue.isBlank()) {
            throw new IllegalArgumentException("cart id and queue are required");
        }
        this.cartId = cartId;
        this.queue = queue;
    }

    public final String cartId() {
        return cartId;
    }

    public final String queue() {
        return queue;
    }
}