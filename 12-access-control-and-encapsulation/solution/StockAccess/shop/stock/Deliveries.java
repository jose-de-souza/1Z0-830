package shop.stock;

/** The only way into Product.receive from outside the package. */
public final class Deliveries {
    public void deliver(Product product, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("quantity must be positive");
        }
        product.receive(quantity);
        Log.line(product.sku() + " +" + quantity);
    }
}
