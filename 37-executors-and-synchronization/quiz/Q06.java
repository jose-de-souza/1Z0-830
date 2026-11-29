// expect: output
// > first true true true no result false
import java.util.concurrent.CancellationException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q06 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            CountDownLatch release = new CountDownLatch(1);
            Future<String> first = executor.submit(() -> {
                release.await();
                return "first";
            });
            Future<String> second = executor.submit(() -> "second");
            boolean cancelled = second.cancel(false);
            release.countDown();
            String result;
            try {
                result = second.get();
            } catch (CancellationException problem) {
                result = "no result";
            }
            System.out.println(first.get() + " " + cancelled + " " + second.isCancelled() + " " + second.isDone()
                    + " " + result + " " + first.cancel(true));
        }
    }
}
