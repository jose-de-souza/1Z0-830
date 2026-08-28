package ecommerce.catalog.api;

import ecommerce.catalog.internal.CatalogRepository;

import java.util.List;

/** Public catalog facade that keeps repository details encapsulated. */
public final class Catalog {
    private final CatalogRepository repository = new CatalogRepository();

    public Catalog() {
    }

    public List<Product> products() {
        return repository.findAll();
    }
}