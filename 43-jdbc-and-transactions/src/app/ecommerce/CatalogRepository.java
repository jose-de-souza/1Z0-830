package ecommerce;

import dev.education.jpamini.Database;
import dev.education.springmini.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public final class CatalogRepository {
    private final dev.education.jpamini.Repository<Category> categories;
    private final dev.education.jpamini.Repository<Product> products;

    public CatalogRepository(Database database) {
        categories = database.repository(Category.class);
        products = database.repository(Product.class);
    }

    public List<Category> categories() { return categories.findAll(); }
    public List<Product> products() { return products.findAll(); }
    public Optional<Product> product(long id) { return products.findById(id); }
    public Product save(Product product) { return product.id() == null ? products.insert(product) : products.update(product); }
    public Category save(Category category) { return categories.insert(category); }
}