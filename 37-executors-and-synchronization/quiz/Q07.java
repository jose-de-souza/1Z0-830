// expect: does not compile
// message: return future.get();
// message: latch.await();
// message: executor.execute(() -> Thread.sleep(1));
// message: 3 errors
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.locks.ReentrantLock;

public class Q07 {
    static int read(Future<Integer> future) {
        return future.get();
    }

    static void pause(CountDownLatch latch) {
        latch.await();
    }

    public static void main(String[] args) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(1);
        ReentrantLock lock = new ReentrantLock();
        executor.submit(() -> {
            Thread.sleep(1);
            return 1;
        });
        executor.execute(() -> Thread.sleep(1));
        lock.lock();
        lock.unlock();
        queue.offer("x");
        executor.shutdown();
    }
}
