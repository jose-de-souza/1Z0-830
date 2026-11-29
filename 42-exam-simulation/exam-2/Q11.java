// objective: Managing Concurrent Code Execution
// key: A, C
// expect: output
// > true false true false false
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;

public class Q11 {
    static boolean accepts(ExecutorService executor) {
        try {
            executor.submit(() -> "late");
            return true;
        } catch (RejectedExecutionException e) {
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        List<Callable<String>> tasks = List.of(() -> "x", () -> "x");
        boolean a = executor.invokeAny(tasks).equals("x");
        boolean b = executor.submit(() -> { }).get() != null;
        boolean c = executor.invokeAll(tasks).get(1).isDone();
        boolean e = executor instanceof ScheduledExecutorService;
        executor.shutdown();
        boolean d = accepts(executor);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
