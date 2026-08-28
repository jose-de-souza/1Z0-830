import java.util.LinkedHashMap;
import java.util.Map;

/** Maintains typed stock quantities by SKU. */
public final class InventoryLedger {
    private final Map<String, Integer> quantities = new LinkedHashMap<>();

    public Integer record(String sku, int quantity) {
        return quantities.put(sku, quantity);
    }

    public Integer recordIfMissing(String sku, int quantity) {
        return quantities.putIfAbsent(sku, quantity);
    }

    public Integer replace(String sku, int quantity) {
        return quantities.replace(sku, quantity);
    }

    public boolean replace(String sku, int expected, int quantity) {
        return quantities.replace(sku, expected, quantity);
    }

    public Integer initialize(String sku, int quantity) {
        return quantities.computeIfAbsent(sku, ignored -> quantity);
    }

    public Integer reserve(String sku, int quantity) {
        return quantities.computeIfPresent(sku,
                (ignored, available) -> available >= quantity ? available - quantity : available);
    }

    public Integer adjust(String sku, int delta) {
        return quantities.compute(sku,
                (ignored, available) -> available == null ? delta : available + delta);
    }

    public Integer receive(String sku, int quantity) {
        return quantities.merge(sku, quantity, Integer::sum);
    }

    public Integer removeWithCompute(String sku) {
        return quantities.computeIfPresent(sku, (ignored, available) -> null);
    }

    public void normalizeNonnegative() {
        quantities.replaceAll((sku, quantity) -> Math.max(quantity, 0));
    }

    public Map<String, Integer> snapshot() {
        return Map.copyOf(quantities);
    }

    public String entries() {
        var text = new StringBuilder();
        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            if (!text.isEmpty()) {
                text.append(", ");
            }
            text.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return text.toString();
    }
}