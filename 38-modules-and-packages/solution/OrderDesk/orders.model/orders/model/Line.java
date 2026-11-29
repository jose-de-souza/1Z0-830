package orders.model;

public record Line(String sku, int quantity, int cents) {
    public int subtotal() {
        return quantity * cents;
    }
}
