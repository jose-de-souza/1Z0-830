import java.util.ArrayList;
import java.util.List;

/** Lets several threads change one counter, without protection and with it. */
public class SynchronizedCounter {
    static class UnsafeCounter {
        private int count;

        void increment() {
            count++;
        }
    }

    static class SafeCounter {
        private int count;

        synchronized void increment() {
            count++;
        }

        synchronized int count() {
            return count;
        }
    }

    static class BlockCounter {
        private final Object lock = new Object();
        private int count;

        void increment() {
            synchronized (lock) {
                count++;
            }
        }

        void incrementTwice() {
            synchronized (lock) {
                increment();
                increment();
            }
        }
    }

    static int total;

    static synchronized void addToTotal() {
        total++;
    }

    static void runOnFourThreads(Runnable task) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int number = 0; number < 4; number++) {
            Thread thread = new Thread(() -> {
                for (int step = 0; step < 50_000; step++) {
                    task.run();
                }
            });
            threads.add(thread);
            thread.start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        UnsafeCounter unsafe = new UnsafeCounter();
        runOnFourThreads(unsafe::increment);
        System.out.println("no protection: at most 200000, usually less: " + (unsafe.count <= 200_000));

        SafeCounter safe = new SafeCounter();
        runOnFourThreads(safe::increment);
        System.out.println("synchronized method: " + safe.count());

        BlockCounter block = new BlockCounter();
        runOnFourThreads(block::increment);
        block.incrementTwice();
        System.out.println("synchronized block: " + block.count);

        runOnFourThreads(SynchronizedCounter::addToTotal);
        System.out.println("static synchronized method: " + total);

        Object monitor = new Object();
        synchronized (monitor) {
            System.out.println(Thread.holdsLock(monitor) + " " + Thread.holdsLock(safe));
        }
        System.out.println(Thread.holdsLock(monitor));
    }
}
