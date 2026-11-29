package shop.plain;

import shop.spi.Labeler;

public class PlainLabeler implements Labeler {
    @Override
    public String label(String sku) {
        return "[" + sku + "]";
    }
}
