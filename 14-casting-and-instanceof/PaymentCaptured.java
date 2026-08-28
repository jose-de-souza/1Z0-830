/** Represents a captured payment with an immutable amount. */
public final class PaymentCaptured extends OrderEvent {
    private final long amountCents;

    public PaymentCaptured(String orderId, long amountCents) {
        super(orderId);
        if (amountCents <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        this.amountCents = amountCents;
    }

    public long amountCents() {
        return amountCents;
    }

    @Override
    public String eventName() {
        return "payment captured";
    }
}