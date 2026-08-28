package ecommerce.catalog.internal;

import ecommerce.catalog.api.Product;

import java.util.List;

/** Internal data source hidden behind the exported Catalog facade. */
public final class CatalogRepository {
    public List<Product> findAll() {
        return List.of(
                new Product("KB-21", "Keyboard", 1400),
                new Product("HD-5", "Drive", 1800));
    }
}