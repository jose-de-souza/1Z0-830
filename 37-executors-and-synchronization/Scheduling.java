import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Runs tasks after a delay and at intervals. */
public class Scheduling {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        try (ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1)) {
            long start = System.nanoTime();
            ScheduledFuture<String> later = scheduler.schedule(() -> "label printed", 60, TimeUnit.MILLISECONDS);
            System.out.println(later.isDone() + " " + later.get() + " "
                    + ((System.nanoTime() - start) / 1_000_000 >= 60));

            AtomicInteger runs = new AtomicInteger();
            CountDownLatch threeRuns = new CountDownLatch(3);
            ScheduledFuture<?> repeating = scheduler.scheduleAtFixedRate(() -> {
                runs.incrementAndGet();
                threeRuns.countDown();
            }, 0, 10, TimeUnit.MILLISECONDS);
            threeRuns.await();
            repeating.cancel(false);
            int counted = runs.get();
            System.out.println((counted >= 3) + " " + repeating.isCancelled() + " " + repeating.isDone());

            CountDownLatch twoRuns = new CountDownLatch(2);
            ScheduledFuture<?> withDelay = scheduler.scheduleWithFixedDelay(twoRuns::countDown, 5, 10,
                    TimeUnit.MILLISECONDS);
            twoRuns.await();
            withDelay.cancel(false);
            System.out.println(withDelay.isCancelled());
        }
    }
}
