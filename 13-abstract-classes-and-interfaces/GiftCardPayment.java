/** Completes a payment transaction for a store gift card. */
public final class GiftCardPayment extends PaymentTransaction {
    private final String giftCardCode;

    public GiftCardPayment(String reference, long amountCents, String giftCardCode) {
        super(reference, amountCents);
        if (giftCardCode == null || giftCardCode.isBlank()) {
            throw new IllegalArgumentException("gift card code must not be blank");
        }
        this.giftCardCode = giftCardCode;
    }

    @Override
    public String paymentMethod() {
        return "gift card " + giftCardCode;
    }
}