/** Specializes the open review branch without joining the permits list directly. */
public final class FraudReview extends CheckoutReview {
    public FraudReview(String cartId) {
        super(cartId, "FRAUD");
    }
}