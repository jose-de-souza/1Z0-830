import java.util.List;
import java.util.concurrent.ForkJoinPool;

/** Demonstrates lifecycle, interruption, virtual threads, and fork/join work. */
public final class ShippingConcurrencyApplication {
    private ShippingConcurrencyApplication() {
    }

    public static void main(String[] args) throws InterruptedException {
        demonstrateLifecycle();

        var service = new VirtualShipmentService();
        var routes = service.routeAll(List.of(
                new ShipmentRequest("O-801", "Lisbon"),
                new ShipmentRequest("O-802", "Warsaw"),
                new ShipmentRequest("O-803", "Oslo")));
        System.out.println("Routes: " + routes);

        try (var pool = new ForkJoinPool(2)) {
            int total = pool.invoke(new ShippingCostTask(
                    List.of(1200, 800, 1500, 500, 1000, 700)));
            System.out.println("Shipping cost: " + total);
        }
    }

    private static void demonstrateLifecycle() throws InterruptedException {
        var probe = new ThreadLifecycleProbe();
        Thread worker = probe.newWorker();
        System.out.println("Lifecycle: before=" + worker.getState());

        worker.start();
        probe.awaitStarted();
        awaitWaiting(worker);
        System.out.println("Lifecycle: blocked=" + worker.getState());

        worker.interrupt();
        worker.join();
        System.out.println("Lifecycle: after=" + worker.getState()
                + " restored=" + probe.interruptRestored()
                + " queueEmpty=" + probe.queueEmpty());
    }

    private static void awaitWaiting(Thread worker) {
        while (worker.getState() != Thread.State.WAITING) {
            Thread.onSpinWait();
        }
    }
}