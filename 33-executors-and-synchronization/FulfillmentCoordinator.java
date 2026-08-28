import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;

/** Creates fulfillment tasks and owns their shared, thread-safe state. */
public final class FulfillmentCoordinator {
    private final InventoryLedger inventory = new InventoryLedger();
    private final RevenueLedger revenue = new RevenueLedger();
    private final ConcurrentHashMap<String, Integer> completedBySku =
            new ConcurrentHashMap<>();
    private volatile boolean accepting = true;

    public List<Callable<FulfillmentResult>> tasksFor(
            List<FulfillmentRequest> requests) {
        return requests.stream()
                .<Callable<FulfillmentResult>>map(request -> () -> fulfill(request))
                .toList();
    }

    private FulfillmentResult fulfill(FulfillmentRequest request) {
        boolean reserved = inventory.reserve(request.sku(), request.quantity());
        if (reserved) {
            revenue.add(request.quantity() * request.unitPriceCents());
            completedBySku.merge(request.sku(), 1, Integer::sum);
        }
        return new FulfillmentResult(request.orderId(), reserved);
    }

    public void stopAccepting() {
        accepting = false;
    }

    public boolean isAccepting() {
        return accepting;
    }

    public int remaining(String sku) {
        return inventory.remaining(sku);
    }

    public int revenueCents() {
        return revenue.totalCents();
    }

    public int completedFor(String sku) {
        return completedBySku.getOrDefault(sku, 0);
    }
}