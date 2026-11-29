import java.io.IOException;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Follows a Future through success, failure, timeout and cancellation. */
public class Futures {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<String> success = executor.submit(() -> "packed");
            System.out.println(success.get() + " " + success.isDone() + " " + success.isCancelled() + " "
                    + success.state());

            Future<String> failure = executor.submit(() -> {
                throw new IOException("printer offline");
            });
            try {
                failure.get();
            } catch (ExecutionException problem) {
                System.out.println("ExecutionException with cause " + problem.getCause().getClass().getSimpleName()
                        + ": " + problem.getCause().getMessage() + " " + failure.isDone() + " " + failure.state());
            }

            CountDownLatch release = new CountDownLatch(1);
            Future<String> slow = executor.submit(() -> {
                release.await();
                return "released";
            });
            try {
                slow.get(50, TimeUnit.MILLISECONDS);
            } catch (TimeoutException problem) {
                System.out.println("TimeoutException; the task goes on: " + slow.isDone() + " " + slow.state());
            }
            release.countDown();
            System.out.println(slow.get() + " " + slow.isDone());

            CountDownLatch never = new CountDownLatch(1);
            Future<String> stuck = executor.submit(() -> {
                never.await();
                return "never";
            });
            System.out.println(stuck.cancel(true) + " " + stuck.isCancelled() + " " + stuck.isDone() + " "
                    + stuck.state() + " " + stuck.cancel(true) + " " + success.cancel(true));
            try {
                stuck.get();
            } catch (CancellationException problem) {
                System.out.println("get() on a cancelled task: CancellationException");
            }
        }
    }
}
