/** Immutable integer inputs for one checkout calculation. */
public record PricingInputs(
        int unitPriceCents, int quantity, int discountPercent,
        int shippingCents, int requestedPoints) {
}