import java.util.HashMap;
import java.util.Map;

/** Protects compound stock checks and updates with one intrinsic lock. */
public final class InventoryLedger {
    private final Map<String, Integer> stock = new HashMap<>(
            Map.of("KB-21", 3, "HD-5", 2));

    public synchronized boolean reserve(String sku, int quantity) {
        int available = stock.getOrDefault(sku, 0);
        if (available < quantity) {
            return false;
        }
        stock.put(sku, available - quantity);
        return true;
    }

    public synchronized int remaining(String sku) {
        return stock.getOrDefault(sku, 0);
    }
}