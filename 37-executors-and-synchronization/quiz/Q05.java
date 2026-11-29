// expect: output
// > interrupted 3 true
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Q05 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        CountDownLatch started = new CountDownLatch(1);
        StringBuilder log = new StringBuilder();
        executor.execute(() -> {
            started.countDown();
            try {
                Thread.sleep(60_000);
                log.append("slept ");
            } catch (InterruptedException interrupted) {
                log.append("interrupted ");
            }
        });
        for (int task = 0; task < 3; task++) {
            executor.execute(() -> log.append("queued "));
        }
        started.await();
        List<Runnable> waiting = executor.shutdownNow();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println(log + "" + waiting.size() + " " + executor.isTerminated());
    }
}
