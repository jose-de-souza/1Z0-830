package catalog.app;

import catalog.api.model.Product;
import java.util.List;

/** Query contract wrapped by a JDK dynamic proxy. */
public interface CatalogRepository {
    List<Product> findAll();

    Product findBySku(String sku);

    default int count() {
        return findAll().size();
    }
}