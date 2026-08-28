/** Calculates inventory values without changing the product. */
public final class InventoryCalculator {
    private InventoryCalculator() {
    }

    public static long stockValueInCents(Product product) {
        return product.unitPriceInCents() * product.stockQuantity();
    }

    public static boolean canFulfill(Product product, int requestedQuantity) {
        return product.active()
                && requestedQuantity > 0
                && product.stockQuantity() >= requestedQuantity;
    }

    public static double shipmentWeightInKilograms(Product product, int requestedQuantity) {
        return product.shippingWeightInKilograms() * requestedQuantity;
    }
}