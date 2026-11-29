// expect: output
// > 50 50
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class Q09 {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger done = new AtomicInteger();
        AtomicInteger virtual = new AtomicInteger();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int task = 0; task < 50; task++) {
                executor.submit(() -> {
                    try {
                        Thread.sleep(20);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    }
                    done.incrementAndGet();
                    if (Thread.currentThread().isVirtual()) {
                        virtual.incrementAndGet();
                    }
                });
            }
        }
        System.out.println(done.get() + " " + virtual.get());
    }
}
