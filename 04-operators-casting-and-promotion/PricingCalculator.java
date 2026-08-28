/** Calculates checkout amounts and interprets checkout option flags. */
public final class PricingCalculator {
    public static final int GIFT_WRAP = 1;
    public static final int EXPRESS_SHIPPING = 1 << 1;

    private PricingCalculator() {
    }

    public static long subtotalInCents(OrderLine line) {
        return line.unitPriceInCents() * line.quantity();
    }

    public static long discountInCents(OrderLine line, int discountPercent) {
        boolean validDiscount = line.discountEligible()
                && discountPercent > 0
                && discountPercent <= 100;
        return validDiscount
                ? subtotalInCents(line) * discountPercent / 100
                : 0;
    }

    public static long shippingInCents(int options) {
        return hasOption(options, EXPRESS_SHIPPING) ? 1_299 : 499;
    }

    public static boolean hasOption(int options, int option) {
        return (options & option) != 0;
    }

    public static int percentageSaved(OrderLine line, int discountPercent) {
        long subtotal = subtotalInCents(line);
        long discount = discountInCents(line, discountPercent);
        return subtotal == 0 ? 0 : (int) (discount * 100 / subtotal);
    }
}