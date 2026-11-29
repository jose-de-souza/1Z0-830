package shop.pricing;

import shop.model.Price;

public class PriceList {
    private PriceList() {
    }

    public static Price priceOf(String sku) {
        return new Price(sku, 1400);
    }
}
