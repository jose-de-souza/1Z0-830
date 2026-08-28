/** Runs deterministic pricing, numeric-boundary, and receipt scenarios. */
public final class CheckoutPricingApplication {
    private CheckoutPricingApplication() {
    }

    public static void main(String[] args) {
        var calculator = new CheckoutPriceCalculator();
        PriceBreakdown price = calculator.calculate(
                new PricingInputs(1_250, 3, 10, 499, 5_000));

        int defaultGrouping = 2 + 3 * 4;
        int explicitGrouping = (2 + 3) * 4;
        double promotedDivision = 7 / 2.0;
        System.out.println("Expressions: " + defaultGrouping + "/"
                + explicitGrouping + "/" + promotedDivision);
        System.out.println("Rounding: floor=" + Math.floor(-2.7)
                + " ceil=" + Math.ceil(-2.7)
                + " round=" + Math.round(2.5));
        System.out.println("Division: floor=" + Math.floorDiv(-7, 3)
                + " remainder=" + Math.floorMod(-7, 3)
                + " ceiling=" + Math.ceilDiv(7, 3));
        System.out.println("Price: " + price);

        String receipt = new ReceiptTextBuilder().build("O-901", price);
        System.out.println("Receipt:\n" + receipt);

        try {
            Math.multiplyExact(Integer.MAX_VALUE, 2);
        } catch (ArithmeticException exception) {
            System.out.println("Overflow: " + exception.getClass().getSimpleName());
        }
    }
}