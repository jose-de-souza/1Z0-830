// objective: Managing Concurrent Code Execution
// key: B
// expect: output
// > done boom null true
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q21 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<String> ok = executor.submit(() -> "done");
        Future<String> bad = executor.submit(() -> {
            throw new IllegalStateException("boom");
        });
        Future<?> plain = executor.submit(() -> System.out.print(""));
        String text = ok.get();
        try {
            text += " " + bad.get();
        } catch (ExecutionException e) {
            text += " " + e.getCause().getMessage();
        }
        executor.shutdown();
        System.out.println(text + " " + plain.get() + " " + executor.isShutdown());
    }
}
