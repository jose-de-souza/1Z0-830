// expect: output
// > ce abd true
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q01 {
    public static void main(String[] args) throws Exception {
        StringBuilder log = new StringBuilder();
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> log.append("a"));
            Future<?> second = executor.submit(() -> log.append("b"));
            Future<String> third = executor.submit(() -> "c");
            Future<String> fourth = executor.submit(() -> log.append("d"), "e");
            System.out.println(third.get() + fourth.get() + " " + log + " " + (second.get() instanceof StringBuilder));
        }
    }
}
