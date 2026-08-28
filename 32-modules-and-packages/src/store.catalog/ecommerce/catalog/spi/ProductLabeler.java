package ecommerce.catalog.spi;

import ecommerce.catalog.api.Product;

/** Service contract for rendering one product label. */
public interface ProductLabeler {
    String label(Product product);
}