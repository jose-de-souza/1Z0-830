/** An immutable checkout line evaluated by promotion behaviors. */
public record CartItem(String sku, int unitPriceCents, int quantity, boolean memberOnly) {
    public int subtotalCents() {
        return unitPriceCents * quantity;
    }
}