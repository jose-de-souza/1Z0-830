// expect: output
// > IOException disk true false true
import java.io.IOException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q03 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<String> future = executor.submit(() -> {
                if (true) {
                    throw new IOException("disk");
                }
                return "saved";
            });
            try {
                System.out.println(future.get());
            } catch (ExecutionException problem) {
                Throwable cause = problem.getCause();
                System.out.println(cause.getClass().getSimpleName() + " " + cause.getMessage() + " "
                        + future.isDone() + " " + future.isCancelled() + " " + (problem instanceof Exception));
            }
        }
    }
}
