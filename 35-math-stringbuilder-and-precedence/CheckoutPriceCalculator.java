/** Calculates a checkout total while making grouping and rounding explicit. */
public final class CheckoutPriceCalculator {
    private static final int ITEMS_PER_PACKAGE = 2;

    public PriceBreakdown calculate(PricingInputs inputs) {
        int subtotal = Math.multiplyExact(inputs.unitPriceCents(), inputs.quantity());
        int discount = subtotal * inputs.discountPercent() / 100;
        int points = Math.clamp(inputs.requestedPoints(), 0, subtotal - discount);
        int total = Math.addExact(
                Math.subtractExact(subtotal, discount + points),
                inputs.shippingCents());
        int packages = Math.ceilDiv(inputs.quantity(), ITEMS_PER_PACKAGE);

        return new PriceBreakdown(
                subtotal, discount, inputs.shippingCents(), points, total, packages);
    }
}