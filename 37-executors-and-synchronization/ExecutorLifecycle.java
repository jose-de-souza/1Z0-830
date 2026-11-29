import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Creates the usual executors and shuts them down in the two ways. */
public class ExecutorLifecycle {
    public static void main(String[] args) throws InterruptedException {
        StringBuilder order = new StringBuilder();
        ExecutorService single = Executors.newSingleThreadExecutor();
        for (int number = 1; number <= 5; number++) {
            int task = number;
            single.execute(() -> order.append(task));
        }
        System.out.println(single.isShutdown() + " " + single.isTerminated());
        single.shutdown();
        System.out.println(single.isShutdown() + " " + single.awaitTermination(5, TimeUnit.SECONDS) + " "
                + single.isTerminated() + " " + order);
        try {
            single.execute(() -> order.append("late"));
        } catch (RejectedExecutionException problem) {
            System.out.println("a task after shutdown() is rejected");
        }

        AtomicInteger finished = new AtomicInteger();
        try (ExecutorService pool = Executors.newFixedThreadPool(4);
                ExecutorService cached = Executors.newCachedThreadPool();
                ExecutorService virtual = Executors.newVirtualThreadPerTaskExecutor()) {
            for (ExecutorService executor : List.of(pool, cached, virtual)) {
                for (int task = 0; task < 20; task++) {
                    executor.execute(finished::incrementAndGet);
                }
            }
        }
        System.out.println("three executors closed, tasks finished: " + finished.get());

        ExecutorService stopped = Executors.newSingleThreadExecutor();
        CountDownLatch running = new CountDownLatch(1);
        StringBuilder log = new StringBuilder();
        stopped.execute(() -> {
            running.countDown();
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException interrupted) {
                log.append("the running task was interrupted");
            }
        });
        stopped.execute(() -> log.append("never runs"));
        stopped.execute(() -> log.append("never runs"));
        running.await();
        List<Runnable> notStarted = stopped.shutdownNow();
        System.out.println(notStarted.size() + " " + stopped.awaitTermination(5, TimeUnit.SECONDS) + " " + log);
    }
}
