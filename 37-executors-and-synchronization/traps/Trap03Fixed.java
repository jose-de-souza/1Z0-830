// expect: output
// > failed: label printer is offline
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class Trap03Fixed {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<?> printing = executor.submit(() -> {
                throw new IllegalStateException("label printer is offline");
            });
            try {
                printing.get();
                System.out.println("all labels printed");
            } catch (ExecutionException problem) {
                System.out.println("failed: " + problem.getCause().getMessage());
            }
        }
    }
}
