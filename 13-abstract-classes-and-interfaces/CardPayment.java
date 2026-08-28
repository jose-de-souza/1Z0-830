/** Completes a payment transaction for a masked payment card. */
public final class CardPayment extends PaymentTransaction {
    private final String maskedCard;

    public CardPayment(String reference, long amountCents, String maskedCard) {
        super(reference, amountCents);
        if (maskedCard == null || maskedCard.isBlank()) {
            throw new IllegalArgumentException("masked card must not be blank");
        }
        this.maskedCard = maskedCard;
    }

    @Override
    public String paymentMethod() {
        return "card " + maskedCard;
    }
}