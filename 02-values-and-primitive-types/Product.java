/** Stores the catalog and inventory facts needed by the storefront. */
public record Product(
        String name,
        long unitPriceInCents,
        int stockQuantity,
        double shippingWeightInKilograms,
        char aisleCode,
        boolean active) {
}