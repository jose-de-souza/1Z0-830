package shop.pricing;

import shop.core.Sku;
import shop.model.Price;

public class PriceList {
    private PriceList() {
    }

    public static Price priceOf(String code) {
        return new Price(new Sku(code), 1400);
    }
}
