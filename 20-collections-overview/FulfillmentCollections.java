import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.Set;

/** Builds collection views for one fulfillment workload. */
public final class FulfillmentCollections {
    private final List<String> orderLines = new ArrayList<>();
    private final Set<String> distinctSkus = new LinkedHashSet<>();
    private final Queue<String> packingQueue = new ArrayDeque<>();
    private final SequencedMap<String, String> orderStates = new LinkedHashMap<>();

    public void accept(String orderId, String sku) {
        orderLines.add(sku);
        distinctSkus.add(sku);
        packingQueue.offer(orderId);
        orderStates.put(orderId, "ACCEPTED");
    }

    public String packNext() {
        String orderId = packingQueue.poll();
        if (orderId != null) {
            orderStates.put(orderId, "PACKED");
        }
        return orderId;
    }

    public List<String> orderLines() {
        return List.copyOf(orderLines);
    }

    public Set<String> distinctSkus() {
        return Set.copyOf(distinctSkus);
    }

    public List<String> queuedOrders() {
        return List.copyOf(packingQueue);
    }

    public Map<String, String> orderStates() {
        return Map.copyOf(orderStates);
    }

    public SequencedCollection<String> mutableOrderLines() {
        return orderLines;
    }

    public SequencedMap<String, String> mutableOrderStates() {
        return orderStates;
    }
}