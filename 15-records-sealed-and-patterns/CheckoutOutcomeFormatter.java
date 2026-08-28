/** Exhaustively formats the sealed checkout hierarchy with record patterns. */
public final class CheckoutOutcomeFormatter {
    public String format(CheckoutOutcome outcome) {
        return switch (outcome) {
            case null -> "No checkout outcome";
            case CheckoutAccepted(
                    String orderId,
                    CustomerRef(String customerId, String tier),
                    Money(long cents, String currency)) when cents >= 10_000 ->
                    orderId + " | priority " + tier + " customer " + customerId
                            + " | " + cents + " " + currency;
            case CheckoutAccepted(
                    String orderId,
                    CustomerRef(String customerId, String tier),
                    Money(long cents, String currency)) ->
                    orderId + " | accepted " + tier + " customer " + customerId
                            + " | " + cents + " " + currency;
            case CheckoutRejected(
                    String cartId,
                    RejectionReason(String code, String message)) ->
                    cartId + " | rejected " + code + " | " + message;
            case CheckoutReview review ->
                    review.cartId() + " | review queue " + review.queue();
        };
    }
}