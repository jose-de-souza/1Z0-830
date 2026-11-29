package shop.stock.api;

import shop.stock.internal.Counter;

/** The part of the stock module that other modules may use. */
public class Stock {
    private Stock() {
    }

    public static int available(String sku) {
        return Counter.count(sku);
    }
}
