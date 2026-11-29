// expect: output
// > null
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class Trap08 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            int[] total = new int[1];
            Future<?> result = executor.submit(() -> {
                total[0] = 6 * 7;
            });
            System.out.println(result.get());
        }
    }
}
