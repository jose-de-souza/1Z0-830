/** Restricts direct checkout outcomes while allowing an extensible review branch. */
public sealed interface CheckoutOutcome
        permits CheckoutAccepted, CheckoutRejected, CheckoutReview {
}