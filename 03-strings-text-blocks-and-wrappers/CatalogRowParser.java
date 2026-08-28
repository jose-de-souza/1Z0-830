/** Converts one trusted comma-separated catalog row into a product. */
public final class CatalogRowParser {
    private CatalogRowParser() {
    }

    public static CatalogProduct parse(String row) {
        String[] fields = row.split(",", -1);
        String sku = fields[0].strip();
        String name = fields[1].strip();
        Integer reorderThreshold = Integer.valueOf(fields[2].strip());
        String description = fields[3].strip().replace("_", " ");
        return new CatalogProduct(sku, name, reorderThreshold, description);
    }
}