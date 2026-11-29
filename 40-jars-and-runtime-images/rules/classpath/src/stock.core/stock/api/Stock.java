package stock.api;

import stock.internal.Counter;

public class Stock {
    private Stock() {
    }

    public static int available(String sku) {
        return Counter.count(sku);
    }
}
