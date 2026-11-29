package shop.stock.api;

public class Stock {
    private Stock() {
    }

    public static int available(String sku) {
        return sku.length();
    }
}
