package catalog.api.model;

import java.util.List;
import java.util.Locale;

/** Immutable catalog entity whose private members require an opened package. */
@CatalogEntity("products")
public final class Product {
    private final String sku;
    private final String title;
    private final int priceCents;
    private final List<String> tags;

    @CatalogConstructor
    private Product(
            @Column("sku") String sku,
            @Column("title") String title,
            @Column("priceCents") int priceCents,
            @Column("tags") List<String> tags) {
        this.sku = sku;
        this.title = title;
        this.priceCents = priceCents;
        this.tags = List.copyOf(tags);
    }

    public String sku() {
        return sku;
    }

    public int priceCents() {
        return priceCents;
    }

    public List<String> tags() {
        return tags;
    }

    @DerivedValue("searchLabel")
    private String searchLabel() {
        return sku + "|" + title.toUpperCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return sku + "@" + priceCents;
    }
}