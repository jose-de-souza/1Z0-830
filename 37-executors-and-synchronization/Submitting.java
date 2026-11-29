import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Hands tasks to an executor in each of the available ways and collects what comes back. */
public class Submitting {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> System.out.println("execute: a Runnable, nothing comes back"));

            Future<?> noResult = executor.submit(() -> System.out.println("submit: a Runnable"));
            System.out.println("its Future gives " + noResult.get());

            Future<Integer> withResult = executor.submit(() -> 6 * 7);
            System.out.println("submit: a Callable gives " + withResult.get());

            Future<String> fixedResult = executor.submit(() -> System.out.println("submit: a Runnable and a value"),
                    "the value");
            System.out.println("its Future gives " + fixedResult.get());
        }

        List<Callable<String>> tasks = List.of(
                () -> {
                    Thread.sleep(80);
                    return "slow";
                },
                () -> "fast",
                () -> {
                    Thread.sleep(30);
                    return "medium";
                });
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            List<Future<String>> futures = executor.invokeAll(tasks);
            StringBuilder results = new StringBuilder();
            for (Future<String> future : futures) {
                results.append(future.isDone()).append(':').append(future.get()).append(' ');
            }
            System.out.println("invokeAll: " + results.toString().strip());

            String any = executor.invokeAny(List.of(() -> "only one task, so its result"));
            System.out.println("invokeAny: " + any);
        }
    }
}
