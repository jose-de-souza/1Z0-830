package shop.plain;

import shop.spi.Labeler;

/** A provider. Its package is not exported; nobody refers to this class by name. */
public class PlainLabeler implements Labeler {
    @Override
    public String label(String sku) {
        return "[" + sku + "]";
    }
}
