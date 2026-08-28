package commerce.inventory;

/** Protects available stock behind validated inventory operations. */
public final class InventoryItem {
    private final String sku;
    private int availableQuantity;

    public InventoryItem(String sku, int openingQuantity) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        if (openingQuantity < 0) {
            throw new IllegalArgumentException("opening quantity must not be negative");
        }
        this.sku = sku;
        availableQuantity = openingQuantity;
    }

    public void reserve(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("reservation quantity must be positive");
        }
        if (quantity > availableQuantity) {
            throw new IllegalArgumentException("insufficient stock for " + sku);
        }
        availableQuantity -= quantity;
    }

    void receive(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("received quantity must be positive");
        }
        availableQuantity += quantity;
    }

    public String summary() {
        return sku + " available: " + availableQuantity;
    }
}