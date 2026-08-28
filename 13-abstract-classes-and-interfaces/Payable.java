/** Defines payment amount behavior shared by unrelated payable types. */
public interface Payable {
    long amountCents();

    String reference();

    default String receiptLine() {
        return normalizedReference() + " paid " + formatCents(amountCents());
    }

    static long requirePositiveAmount(long amountCents) {
        if (amountCents <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        return amountCents;
    }

    private String normalizedReference() {
        return reference().trim().toUpperCase();
    }

    private static String formatCents(long amountCents) {
        return amountCents + " cents";
    }
}