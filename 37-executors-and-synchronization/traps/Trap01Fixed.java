// expect: output
// > first
// > second
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Trap01Fixed {
    public static void main(String[] args) throws Exception {
        try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
            executor.execute(() -> System.out.println("first"));
            executor.execute(() -> System.out.println("second"));
        }
    }
}
