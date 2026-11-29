// expect: output
// > first failed
// > true
import java.util.concurrent.locks.ReentrantLock;

public class Trap05Fixed {
    static final ReentrantLock LOCK = new ReentrantLock();

    static void reserve(int quantity) {
        LOCK.lock();
        try {
            if (quantity <= 0) {
                throw new IllegalArgumentException("quantity must be positive");
            }
        } finally {
            LOCK.unlock();
        }
    }

    public static void main(String[] args) throws Exception {
        Thread first = new Thread(() -> reserve(0));
        first.setUncaughtExceptionHandler((thread, problem) -> System.out.println("first failed"));
        first.start();
        first.join();
        boolean[] gotLock = new boolean[1];
        Thread second = new Thread(() -> gotLock[0] = LOCK.tryLock());
        second.start();
        second.join();
        System.out.println(gotLock[0]);
    }
}
