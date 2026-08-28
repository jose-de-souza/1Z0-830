/** Prices one order line with discount and checkout options. */
public class CheckoutApplication {
    public static void main(String[] arguments) {
        OrderLine keyboard = new OrderLine("KB-21", 12_999L, 2, true);
        int options = PricingCalculator.GIFT_WRAP | PricingCalculator.EXPRESS_SHIPPING;

        long subtotal = PricingCalculator.subtotalInCents(keyboard);
        long discount = PricingCalculator.discountInCents(keyboard, 15);
        long shipping = PricingCalculator.shippingInCents(options);
        long total = subtotal - discount + shipping;

        System.out.println("Subtotal: " + subtotal + " cents");
        System.out.println("Discount: " + discount + " cents");
        System.out.println("Shipping: " + shipping + " cents");
        System.out.println("Total: " + total + " cents");
        System.out.println("Saved: "
            + PricingCalculator.percentageSaved(keyboard, 15) + "%");
        System.out.println("Gift wrap: "
                + PricingCalculator.hasOption(options, PricingCalculator.GIFT_WRAP));
    }
}