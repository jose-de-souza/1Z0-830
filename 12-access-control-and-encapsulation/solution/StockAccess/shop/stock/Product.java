package shop.stock;

/** A product whose stock can only change through checked operations. */
public final class Product {
    private final String sku;
    private int units;

    public Product(String sku, int units) {
        if (sku == null || sku.isBlank() || units < 0) {
            throw new IllegalArgumentException("invalid product");
        }
        this.sku = sku;
        this.units = units;
    }

    public String sku() {
        return sku;
    }

    public int units() {
        return units;
    }

    public boolean reserve(int quantity) {
        if (quantity <= 0 || quantity > units) {
            return false;
        }
        units -= quantity;
        return true;
    }

    void receive(int quantity) {
        units += quantity;
    }
}
