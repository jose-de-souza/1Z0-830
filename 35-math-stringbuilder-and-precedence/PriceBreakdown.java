/** Exact cent-based values produced by the pricing calculation. */
public record PriceBreakdown(
        int subtotalCents, int discountCents, int shippingCents,
        int pointsApplied, int totalCents, int packages) {
}