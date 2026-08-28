/** An immutable order line processed by stream pipelines. */
public record OrderLine(String sku, String category, int quantity, int unitPriceCents) {
    public int subtotalCents() {
        return quantity * unitPriceCents;
    }
}