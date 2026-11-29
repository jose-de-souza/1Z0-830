// expect: output
// > xyz 3
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q02 {
    static Callable<String> task(String name, int millis) {
        return () -> {
            Thread.sleep(millis);
            return name;
        };
    }

    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            List<Future<String>> futures = executor.invokeAll(List.of(task("x", 90), task("y", 10), task("z", 50)));
            StringBuilder result = new StringBuilder();
            int done = 0;
            for (Future<String> future : futures) {
                if (future.isDone()) {
                    done++;
                }
                result.append(future.get());
            }
            System.out.println(result + " " + done);
        }
    }
}
