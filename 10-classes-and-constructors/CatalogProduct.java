/** Represents a product created in a valid initial state. */
public final class CatalogProduct {
    private final String sku;
    private final String name;
    private final long unitPriceCents;
    private int stockQuantity;

    public CatalogProduct(String sku, String name, long unitPriceCents) {
        this(sku, name, unitPriceCents, 0);
    }

    public CatalogProduct(String sku, String name, long unitPriceCents, int stockQuantity) {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("sku must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name must not be blank");
        }
        if (unitPriceCents < 0 || stockQuantity < 0) {
            throw new IllegalArgumentException("price and stock must not be negative");
        }

        this.sku = sku;
        this.name = name;
        this.unitPriceCents = unitPriceCents;
        this.stockQuantity = stockQuantity;
    }

    public void receiveStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        stockQuantity += quantity;
    }

    public String description() {
        return sku + " | " + name + " | " + unitPriceCents + " cents | stock " + stockQuantity;
    }
}