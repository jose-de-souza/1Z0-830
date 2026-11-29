// expect: output
// > 42
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Trap08Fixed {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            Future<Integer> result = executor.submit(() -> 6 * 7);
            System.out.println(result.get());
        }
    }
}
