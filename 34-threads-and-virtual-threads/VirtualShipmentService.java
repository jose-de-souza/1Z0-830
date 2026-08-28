import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Runs independent blocking-style shipment lookups on virtual threads. */
public final class VirtualShipmentService {
    private static final ThreadLocal<String> CURRENT_ORDER = new ThreadLocal<>();

    public List<ShipmentResult> routeAll(List<ShipmentRequest> requests)
            throws InterruptedException {
        try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<ShipmentResult>> futures = executor.invokeAll(
                    requests.stream()
                            .<Callable<ShipmentResult>>map(request ->
                                    () -> route(request))
                            .toList());
            return futures.stream()
                    .map(VirtualShipmentService::completedResult)
                    .toList();
        }
    }

    private ShipmentResult route(ShipmentRequest request) {
        CURRENT_ORDER.set(request.orderId());
        try {
            String route = switch (request.destination()) {
                case "Lisbon" -> "ATLANTIC";
                case "Warsaw" -> "CENTRAL";
                default -> "STANDARD";
            };
            return new ShipmentResult(
                    CURRENT_ORDER.get(), route, Thread.currentThread().isVirtual());
        } finally {
            CURRENT_ORDER.remove();
        }
    }

    private static ShipmentResult completedResult(Future<ShipmentResult> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while collecting routes", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Routing failed", exception.getCause());
        }
    }
}