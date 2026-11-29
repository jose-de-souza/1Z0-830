import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/** Protects data with a Lock object instead of synchronized. */
public class Locks {
    static class Ledger {
        private final Lock lock = new ReentrantLock();
        private int cents;

        void add(int amount) {
            lock.lock();
            try {
                cents += amount;
            } finally {
                lock.unlock();
            }
        }

        int cents() {
            lock.lock();
            try {
                return cents;
            } finally {
                lock.unlock();
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Ledger ledger = new Ledger();
        Thread[] threads = new Thread[4];
        for (int number = 0; number < threads.length; number++) {
            threads[number] = new Thread(() -> {
                for (int step = 0; step < 50_000; step++) {
                    ledger.add(1);
                }
            });
            threads[number].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println(ledger.cents());

        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        lock.lock();
        System.out.println(lock.isLocked() + " " + lock.isHeldByCurrentThread() + " " + lock.getHoldCount());

        CountDownLatch tried = new CountDownLatch(1);
        boolean[] otherThread = new boolean[2];
        Thread other = new Thread(() -> {
            otherThread[0] = lock.tryLock();
            try {
                otherThread[1] = lock.tryLock(50, TimeUnit.MILLISECONDS);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            tried.countDown();
        });
        other.start();
        tried.await();
        System.out.println(otherThread[0] + " " + otherThread[1] + " " + lock.tryLock() + " " + lock.getHoldCount());

        lock.unlock();
        lock.unlock();
        lock.unlock();
        System.out.println(lock.isLocked() + " " + lock.getHoldCount());
        try {
            lock.unlock();
        } catch (IllegalMonitorStateException problem) {
            System.out.println("unlock() without holding the lock throws");
        }
    }
}
