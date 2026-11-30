package ecommerce;

import dev.education.springmini.Service;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

@Service
public final class CatalogService {
    private final CatalogRepository catalog;

    public CatalogService(CatalogRepository catalog) {
        this.catalog = catalog;
    }

    public List<Product> products(String query) {
        String term = query.strip().toLowerCase(Locale.ROOT);
        return catalog.products().stream().filter(Product::active)
                .filter(product -> term.isEmpty() || (product.sku() + " " + product.name() + " " + product.description())
                        .toLowerCase(Locale.ROOT).contains(term)).toList();
    }

    public List<Category> categories() { return catalog.categories(); }

    public Product product(long id) {
        return catalog.product(id).filter(Product::active)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
    }

    public Product create(String sku, String name, String description, long categoryId, BigDecimal price, int stock) {
        catalog.categories().stream().filter(category -> category.id() == categoryId).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Category not found: " + categoryId));
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative");
        if (price.stripTrailingZeros().scale() > 2) throw new IllegalArgumentException("Price has at most two decimals");
        BigDecimal normalized = price.setScale(2, RoundingMode.UNNECESSARY);
        if (normalized.signum() <= 0) throw new IllegalArgumentException("Price must be positive");
        return catalog.save(new Product(null, sku.strip().toUpperCase(Locale.ROOT), name.strip(), description.strip(),
                categoryId, normalized, stock, true, 0));
    }

    public Product adjustStock(long id, int adjustment) {
        Product product = product(id);
        int next = Math.addExact(product.stock(), adjustment);
        if (next < 0) throw new IllegalArgumentException("Insufficient stock for " + product.name());
        return catalog.save(product.withStock(next));
    }

    public Product changePrice(long id, BigDecimal price) {
        if (price.signum() <= 0 || price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Price must be positive, with at most two decimals");
        }
        return catalog.save(product(id).withPrice(price.setScale(2, RoundingMode.UNNECESSARY)));
    }

    public Product deactivate(long id) {
        return catalog.save(product(id).inactive());
    }
}