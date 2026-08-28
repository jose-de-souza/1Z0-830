import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Runs deterministic fulfillment, timeout, and scheduling scenarios. */
public final class FulfillmentExecutorApplication {
    private FulfillmentExecutorApplication() {
    }

    public static void main(String[] args) throws InterruptedException {
        var coordinator = new FulfillmentCoordinator();
        var requests = List.of(
                new FulfillmentRequest("O-701", "KB-21", 2, 1_400),
                new FulfillmentRequest("O-702", "HD-5", 1, 1_800),
                new FulfillmentRequest("O-703", "KB-21", 1, 1_400));

        List<Future<FulfillmentResult>> futures;
        try (var executor = Executors.newFixedThreadPool(3)) {
            futures = executor.invokeAll(coordinator.tasksFor(requests));
        }

        System.out.println("Results: " + futures.stream()
                .map(FulfillmentExecutorApplication::completedResult)
                .toList());
        coordinator.stopAccepting();
        System.out.println("State: KB-21=" + coordinator.remaining("KB-21")
                + " HD-5=" + coordinator.remaining("HD-5")
                + " revenue=" + coordinator.revenueCents()
                + " accepting=" + coordinator.isAccepting());
        System.out.println("Completed: KB-21=" + coordinator.completedFor("KB-21")
                + " HD-5=" + coordinator.completedFor("HD-5"));

        demonstrateTimeout();
        demonstrateScheduling();
    }

    private static FulfillmentResult completedResult(
            Future<FulfillmentResult> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while collecting results", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Fulfillment failed", exception.getCause());
        }
    }

    private static void demonstrateTimeout() throws InterruptedException {
        try (var executor = Executors.newSingleThreadExecutor()) {
            CountDownLatch release = new CountDownLatch(1);
            Future<String> blocked = executor.submit(() -> {
                release.await();
                return "released";
            });
            try {
                blocked.get(20, TimeUnit.MILLISECONDS);
            } catch (TimeoutException exception) {
                System.out.println("Timed out: true");
            } catch (ExecutionException exception) {
                throw new IllegalStateException("Blocked task failed", exception.getCause());
            }
            blocked.cancel(true);
            System.out.println("Cancelled: done=" + blocked.isDone()
                    + " cancelled=" + blocked.isCancelled());
        }
    }

    private static void demonstrateScheduling() throws InterruptedException {
        try (var scheduler = Executors.newSingleThreadScheduledExecutor()) {
            CountDownLatch ran = new CountDownLatch(1);
            Future<?> periodic = scheduler.scheduleAtFixedRate(
                    ran::countDown, 0, 1, TimeUnit.DAYS);
            ran.await();
            periodic.cancel(false);
            System.out.println("Scheduled: cancelled=" + periodic.isCancelled());
        }
    }
}