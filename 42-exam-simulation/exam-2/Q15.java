// objective: Managing Concurrent Code Execution
// key: A
// expect: output
// > true true true true cancelled
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q15 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        Future<String> slow = executor.submit(() -> {
            started.countDown();
            Thread.sleep(60_000);
            return "slow";
        });
        Future<String> queued = executor.submit(() -> "queued");
        started.await();
        String text = queued.cancel(false) + " " + slow.cancel(true) + " " + slow.isDone() + " " + slow.isCancelled();
        try {
            text += " " + slow.get();
        } catch (CancellationException e) {
            text += " cancelled";
        }
        executor.shutdown();
        System.out.println(text);
    }
}
