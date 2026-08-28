/** Shares validated payment state while requiring a concrete payment method. */
public abstract class PaymentTransaction implements Payable, Auditable {
    private final String reference;
    private final long amountCents;

    protected PaymentTransaction(String reference, long amountCents) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("reference must not be blank");
        }
        this.reference = reference;
        this.amountCents = Payable.requirePositiveAmount(amountCents);
    }

    @Override
    public final String reference() {
        return reference;
    }

    @Override
    public final long amountCents() {
        return amountCents;
    }

    @Override
    public final String auditCategory() {
        return "PAYMENT";
    }

    public abstract String paymentMethod();

    public final String summary() {
        return reference + " | " + paymentMethod() + " | " + amountCents + " cents";
    }
}