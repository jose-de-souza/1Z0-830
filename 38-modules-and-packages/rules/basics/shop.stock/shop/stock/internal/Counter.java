package shop.stock.internal;

/** Public, and still out of reach for other modules: its package is not exported. */
public class Counter {
    public static int count(String sku) {
        return sku.length() * 2;
    }
}
