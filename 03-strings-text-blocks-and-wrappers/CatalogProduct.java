/** Stores imported product text and a wrapper-based reorder threshold. */
public record CatalogProduct(
        String sku,
        String name,
        Integer reorderThreshold,
        String description) {
}