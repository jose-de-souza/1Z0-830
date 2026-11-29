// expect: output
// > rejected true 4 true true
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Q04 {
    public static void main(String[] args) throws Exception {
        AtomicInteger ran = new AtomicInteger();
        ExecutorService executor = Executors.newSingleThreadExecutor();
        for (int task = 0; task < 4; task++) {
            executor.execute(() -> {
                try {
                    Thread.sleep(20);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
                ran.incrementAndGet();
            });
        }
        executor.shutdown();
        String rejected = "accepted";
        try {
            executor.execute(ran::incrementAndGet);
        } catch (RejectedExecutionException problem) {
            rejected = "rejected";
        }
        boolean finished = executor.awaitTermination(5, TimeUnit.SECONDS);
        System.out.println(rejected + " " + finished + " " + ran.get() + " " + executor.isShutdown() + " "
                + executor.isTerminated());
    }
}
