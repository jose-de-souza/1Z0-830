/** Stores one product selection for checkout pricing. */
public record OrderLine(
        String sku,
        long unitPriceInCents,
        int quantity,
        boolean discountEligible) {
}