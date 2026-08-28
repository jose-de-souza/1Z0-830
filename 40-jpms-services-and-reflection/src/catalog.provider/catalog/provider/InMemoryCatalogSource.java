package catalog.provider;

import catalog.api.CatalogSource;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Concealed service provider supplying deterministic catalog rows. */
public final class InMemoryCatalogSource implements CatalogSource {
    private InMemoryCatalogSource() {
    }

    public static CatalogSource provider() {
        return new InMemoryCatalogSource();
    }

    @Override
    public String name() {
        return "memory-catalog";
    }

    @Override
    public List<Map<String, Object>> rows() {
        return List.of(
                row("KB-21", "Mechanical Keyboard", 8900, List.of("input", "featured")),
                row("MS-10", "Wireless Mouse", 2500, List.of("input")));
    }

    private Map<String, Object> row(
            String sku, String title, int priceCents, List<String> tags) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("sku", sku);
        row.put("title", title);
        row.put("priceCents", priceCents);
        row.put("tags", tags);
        return Map.copyOf(row);
    }
}