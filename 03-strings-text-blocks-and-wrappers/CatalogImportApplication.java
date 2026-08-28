/** Imports and displays a small storefront catalog. */
public class CatalogImportApplication {
    public static void main(String[] arguments) {
        String catalogText = """
                sku,name,reorderThreshold,description
                KB-21, Mechanical Keyboard ,12,Quiet_switches
                MS-10, Wireless Mouse,20,Compact_travel_mouse
                """;

        String normalizedCatalog = catalogText.strip();
        String[] rows = normalizedCatalog.split("\\R");
        CatalogProduct keyboard = CatalogRowParser.parse(rows[1]);
        CatalogProduct mouse = CatalogRowParser.parse(rows[2]);

        System.out.println(format(keyboard));
        System.out.println(format(mouse));
        System.out.println("Imported products: " + (rows.length - 1));
    }

    private static String format(CatalogProduct product) {
        return String.join(" | ",
                product.sku(),
                product.name(),
                product.reorderThreshold().toString(),
                product.description());
    }
}