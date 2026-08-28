/** Runs every direct checkout-outcome branch and a review specialization. */
public final class ModernCheckoutApplication {
    private ModernCheckoutApplication() {
    }

    public static void main(String[] args) {
        var formatter = new CheckoutOutcomeFormatter();
        CheckoutOutcome standard = new CheckoutAccepted(
                "ORD-150", new CustomerRef("CUS-4", "standard"), new Money(4_500, "usd"));
        CheckoutOutcome priority = new CheckoutAccepted(
                "ORD-151", new CustomerRef("CUS-7", "gold"), new Money(18_900, "eur"));
        CheckoutOutcome rejected = new CheckoutRejected(
                "CART-88", new RejectionReason("stock", "keyboard unavailable"));
        CheckoutOutcome review = new FraudReview("CART-89");

        System.out.println(formatter.format(null));
        System.out.println(formatter.format(standard));
        System.out.println(formatter.format(priority));
        System.out.println(formatter.format(rejected));
        System.out.println(formatter.format(review));
        System.out.println("Equal money: " + new Money(4_500, "usd").equals(new Money(4_500, "USD")));
    }
}