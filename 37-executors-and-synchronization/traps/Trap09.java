// expect: output
// > 1 true
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Trap09 {
    public static void main(String[] args) throws Exception {
        AtomicInteger runs = new AtomicInteger();
        try (ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor()) {
            var task = scheduler.scheduleAtFixedRate(() -> {
                runs.incrementAndGet();
                throw new IllegalStateException("scanner jammed");
            }, 0, 10, TimeUnit.MILLISECONDS);
            Thread.sleep(200);
            System.out.println(runs.get() + " " + task.isDone());
            task.cancel(false);
        }
    }
}
