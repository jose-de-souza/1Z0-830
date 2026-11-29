// expect: throws java.util.concurrent.ExecutionException
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Trap02 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<Integer> quantity = executor.submit(() -> Integer.parseInt("two"));
            try {
                System.out.println(quantity.get());
            } catch (NumberFormatException problem) {
                System.out.println("not a number");
            }
        }
    }
}
