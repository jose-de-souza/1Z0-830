package shop.fancy;

import shop.spi.Labeler;

public class FancyLabeler implements Labeler {
    @Override
    public String label(String sku) {
        return "*" + sku + "*";
    }
}
