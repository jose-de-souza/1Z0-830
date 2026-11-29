// expect: output
// > 30000 60000 true 2 true true
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class Q09 {
    static int plain;
    static final AtomicInteger atomic = new AtomicInteger();
    static final ReentrantLock lock = new ReentrantLock();

    static synchronized void add() {
        plain++;
    }

    public static void main(String[] args) throws Exception {
        Thread[] threads = new Thread[3];
        for (int number = 0; number < threads.length; number++) {
            threads[number] = new Thread(() -> {
                for (int step = 0; step < 10_000; step++) {
                    add();
                    atomic.addAndGet(2);
                }
            });
            threads[number].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        lock.lock();
        boolean again = lock.tryLock();
        int holds = lock.getHoldCount();
        lock.unlock();
        System.out.println(plain + " " + atomic.get() + " " + again + " " + holds + " " + lock.isLocked() + " "
                + lock.isHeldByCurrentThread());
    }
}
