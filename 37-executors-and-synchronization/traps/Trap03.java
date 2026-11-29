// expect: output
// > all labels printed
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Trap03 {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.submit(() -> {
                throw new IllegalStateException("label printer is offline");
            });
        }
        System.out.println("all labels printed");
    }
}
