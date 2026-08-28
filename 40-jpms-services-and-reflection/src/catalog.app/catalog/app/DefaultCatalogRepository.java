package catalog.app;

import catalog.api.CatalogSource;
import catalog.api.model.Product;
import java.util.List;
import java.util.NoSuchElementException;

/** Materializes service rows once and answers catalog queries. */
public final class DefaultCatalogRepository implements CatalogRepository {
    private final List<Product> products;

    public DefaultCatalogRepository(
            CatalogSource source, ReflectiveRowMapper<Product> mapper) {
        products = source.rows().stream().map(mapper::map).toList();
    }

    @Override
    public List<Product> findAll() {
        return products;
    }

    @Override
    public Product findBySku(String sku) {
        return products.stream()
                .filter(product -> product.sku().equals(sku))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Unknown SKU: " + sku));
    }
}