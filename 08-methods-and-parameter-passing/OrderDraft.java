/** Accumulates product SKUs while an order is being assembled. */
public final class OrderDraft {
    private final String orderId;
    private final StringBuilder skuList = new StringBuilder();

    public OrderDraft(String orderId) {
        this.orderId = orderId;
    }

    public void addSku(String sku) {
        if (!skuList.isEmpty()) {
            skuList.append(',');
        }
        skuList.append(sku);
    }

    public String summary() {
        return orderId + "[" + skuList + "]";
    }
}