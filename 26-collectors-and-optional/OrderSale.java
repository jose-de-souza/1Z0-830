/** An immutable completed order line used in sales reports. */
public record OrderSale(String orderId, String category, String sku,
                        int quantity, int unitPriceCents) {
    public int subtotalCents() {
        return quantity * unitPriceCents;
    }
}