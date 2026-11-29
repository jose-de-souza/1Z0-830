// expect: output
// > true false
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Trap09Fixed {
    public static void main(String[] args) throws Exception {
        AtomicInteger failures = new AtomicInteger();
        CountDownLatch threeRuns = new CountDownLatch(3);
        try (ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor()) {
            var task = scheduler.scheduleAtFixedRate(() -> {
                try {
                    throw new IllegalStateException("scanner jammed");
                } catch (IllegalStateException problem) {
                    failures.incrementAndGet();
                }
                threeRuns.countDown();
            }, 0, 10, TimeUnit.MILLISECONDS);
            threeRuns.await();
            System.out.println((failures.get() >= 3) + " " + task.isDone());
            task.cancel(false);
        }
    }
}
