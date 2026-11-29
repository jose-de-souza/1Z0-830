// expect: output
// > not a number: NumberFormatException
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class Trap02Fixed {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<Integer> quantity = executor.submit(() -> Integer.parseInt("two"));
            try {
                System.out.println(quantity.get());
            } catch (ExecutionException problem) {
                System.out.println("not a number: " + problem.getCause().getClass().getSimpleName());
            }
        }
    }
}
