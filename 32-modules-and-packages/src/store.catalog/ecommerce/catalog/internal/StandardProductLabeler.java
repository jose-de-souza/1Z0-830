package ecommerce.catalog.internal;

import ecommerce.catalog.api.Product;
import ecommerce.catalog.spi.ProductLabeler;

/** Hidden provider instantiated by the module service mechanism. */
public final class StandardProductLabeler implements ProductLabeler {
    public StandardProductLabeler() {
    }

    @Override
    public String label(Product product) {
        return product.sku() + " - " + product.name();
    }
}