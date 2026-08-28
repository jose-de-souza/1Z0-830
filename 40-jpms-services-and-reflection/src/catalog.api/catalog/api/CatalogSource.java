package catalog.api;

import java.util.List;
import java.util.Map;

/** Supplies raw catalog rows across the service boundary. */
public interface CatalogSource {
    String name();

    List<Map<String, Object>> rows();
}