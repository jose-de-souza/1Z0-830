package shop.stock.internal;

public class Counter {
    private Counter() {
    }

    public static int count(String sku) {
        return sku.length() * 2;
    }
}
