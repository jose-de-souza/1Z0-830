import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.ReentrantLock;

/** Runs deterministic shared-state tasks and closes the owned executor. */
public class ExecutorsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) throws Exception {
        LockedTotal lockedTotal = new LockedTotal();
        SynchronizedCounter counter = new SynchronizedCounter();
        ConcurrentHashMap<String, Integer> frequencies = new ConcurrentHashMap<>();
        VisibilitySwitch visibility = new VisibilitySwitch();

        try (var executor = Executors.newFixedThreadPool(3)) {
            var tasks = List.of(1, 2, 3).stream()
                    .<java.util.concurrent.Callable<Integer>>map(value -> () -> {
                        lockedTotal.add(value);
                        counter.increment();
                        frequencies.merge("completed", 1, Integer::sum);
                        return value * value;
                    })
                    .toList();

            var futures = executor.invokeAll(tasks);
            System.out.println("squares=" + futures.stream()
                    .map(ExecutorsExample::completedValue)
                    .toList());
        } // close rejects new work and waits for submitted tasks to terminate.

        visibility.publish();
        System.out.println("lockedTotal=" + lockedTotal.get()
                + " synchronizedCount=" + counter.get()
                + " mapCount=" + frequencies.get("completed")
                + " accepting=" + visibility.accepting);

        try (var executor = Executors.newSingleThreadExecutor()) {
            CountDownLatch release = new CountDownLatch(1);
            Future<String> blocked = executor.submit(() -> {
                release.await();
                return "released";
            });
            try {
                blocked.get(20, TimeUnit.MILLISECONDS);
            } catch (TimeoutException exception) {
                System.out.println("futureTimedOut=true");
            }
            blocked.cancel(true);
            System.out.println("future done=" + blocked.isDone()
                    + " cancelled=" + blocked.isCancelled());
        }

        try (var scheduler = Executors.newSingleThreadScheduledExecutor()) {
            CountDownLatch ran = new CountDownLatch(1);
            Future<?> periodic = scheduler.scheduleAtFixedRate(
                    ran::countDown, 0, 1, TimeUnit.DAYS);
            ran.await();
            periodic.cancel(false);
            System.out.println("periodic cancelled=" + periodic.isCancelled());
        }
    }

    static int completedValue(Future<Integer> future) {
        try {
            return future.get();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for a task", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("Task failed", exception.getCause());
        }
    }

    static final class LockedTotal {
        private final ReentrantLock lock = new ReentrantLock();
        private int total;

        void add(int value) {
            lock.lock();
            try {
                total += value;
            } finally {
                lock.unlock();
            }
        }

        int get() {
            lock.lock();
            try {
                return total;
            } finally {
                lock.unlock();
            }
        }
    }

    static final class SynchronizedCounter {
        private int count;

        synchronized void increment() {
            count++;
        }

        synchronized int get() {
            return count;
        }
    }

    static final class VisibilitySwitch {
        volatile boolean accepting = true;

        void publish() {
            accepting = false;
        }
    }
}