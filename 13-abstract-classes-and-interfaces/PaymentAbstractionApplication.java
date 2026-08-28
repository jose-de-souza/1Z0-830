/** Runs payments through abstract-class and interface references. */
public final class PaymentAbstractionApplication {
    private PaymentAbstractionApplication() {
    }

    public static void main(String[] args) {
        PaymentTransaction card = new CardPayment("pay-130", 15_999, "**** 4242");
        PaymentTransaction giftCard = new GiftCardPayment("pay-131", 3_500, "GIFT-7A");

        System.out.println(card.summary());
        System.out.println(giftCard.summary());

        Payable payable = card;
        Auditable auditable = card;
        System.out.println(payable.receiptLine());
        System.out.println(auditable.auditEntry());
    }
}