// objective: Managing Concurrent Code Execution
// key: D
// expect: output
// > abv true false
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Q41 {
    public static void main(String[] args) throws Exception {
        List<Callable<String>> tasks = List.of(
                () -> { Thread.sleep(50); return "a"; },
                () -> "b",
                () -> Thread.currentThread().isVirtual() ? "v" : "p");
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        StringBuilder text = new StringBuilder();
        try (executor) {
            for (Future<String> future : executor.invokeAll(tasks)) {
                text.append(future.get());
            }
        }
        System.out.println(text + " " + executor.isTerminated() + " " + Thread.currentThread().isVirtual());
    }
}
