// expect: throws java.util.concurrent.RejectedExecutionException
// > first
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Trap01 {
    public static void main(String[] args) throws Exception {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> System.out.println("first"));
        executor.shutdown();
        executor.execute(() -> System.out.println("second"));
    }
}
