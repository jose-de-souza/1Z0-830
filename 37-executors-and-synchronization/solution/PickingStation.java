// expect: output
// > 800 200 {KB-21=0, MS-10=0} {KB-21=500, MS-10=300} 970000
// > label for 800 true
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class PickingStation {
    record Pick(String orderId, String sku, int quantity) {
    }

    static class Shelf {
        private final Map<String, Integer> stock = new TreeMap<>(Map.of("KB-21", 500, "MS-10", 300));

        synchronized boolean take(String sku, int quantity) {
            int available = stock.getOrDefault(sku, 0);
            if (available < quantity) {
                return false;
            }
            stock.put(sku, available - quantity);
            return true;
        }

        synchronized Map<String, Integer> snapshot() {
            return new TreeMap<>(stock);
        }
    }

    static class Revenue {
        private final ReentrantLock lock = new ReentrantLock();
        private long cents;

        void add(long amount) {
            lock.lock();
            try {
                cents += amount;
            } finally {
                lock.unlock();
            }
        }

        long cents() {
            lock.lock();
            try {
                return cents;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Shelf shelf = new Shelf();
        Revenue revenue = new Revenue();
        AtomicInteger refused = new AtomicInteger();
        Map<String, Integer> picksBySku = new ConcurrentHashMap<>();

        List<Callable<Boolean>> tasks = new ArrayList<>();
        for (int number = 0; number < 1000; number++) {
            Pick pick = new Pick("O-" + number, number % 2 == 0 ? "KB-21" : "MS-10", 1);
            tasks.add(() -> {
                if (!shelf.take(pick.sku(), pick.quantity())) {
                    refused.incrementAndGet();
                    return false;
                }
                revenue.add(pick.sku().equals("KB-21") ? 1400 : 900);
                picksBySku.merge(pick.sku(), 1, Integer::sum);
                return true;
            });
        }

        int accepted = 0;
        try (ExecutorService executor = Executors.newFixedThreadPool(8)) {
            for (Future<Boolean> future : executor.invokeAll(tasks)) {
                try {
                    if (future.get()) {
                        accepted++;
                    }
                } catch (ExecutionException problem) {
                    System.out.println("a pick failed: " + problem.getCause());
                }
            }
        }
        System.out.println(accepted + " " + refused.get() + " " + shelf.snapshot() + " "
                + new TreeMap<>(picksBySku) + " " + revenue.cents());

        try (ExecutorService virtual = Executors.newVirtualThreadPerTaskExecutor()) {
            Future<String> label = virtual.submit(() -> "label for " + accepted(shelf));
            System.out.println(label.get() + " " + label.isDone());
        } catch (ExecutionException problem) {
            System.out.println("label failed: " + problem.getCause());
        }
    }

    static int accepted(Shelf shelf) {
        int left = 0;
        for (int quantity : shelf.snapshot().values()) {
            left += quantity;
        }
        return 800 - left;
    }
}
