/** Immutable product quantity and unit price within an order. */
public record OrderLine(
        String sku, String category, int quantity, int unitPriceCents) {
    public int revenueCents() {
        return Math.multiplyExact(quantity, unitPriceCents);
    }
}