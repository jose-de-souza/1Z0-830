package shop.pricing;

import shop.model.Price;

/** Its public method returns a type of another module, which is why that module is required transitively. */
public class PriceList {
    private PriceList() {
    }

    public static Price priceOf(String sku) {
        return new Price(sku, sku.startsWith("KB") ? 1400 : 900);
    }
}
