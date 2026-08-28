package ecommerce.catalog.api;

/** An immutable product exposed by the catalog module. */
public record Product(String sku, String name, int priceCents) {
}