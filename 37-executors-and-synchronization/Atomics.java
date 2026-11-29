import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/** Uses volatile for a flag and atomic classes for values that several threads change. */
public class Atomics {
    static volatile boolean running = true;
    static volatile int volatileCount;
    static final AtomicInteger atomicCount = new AtomicInteger();

    public static void main(String[] args) throws InterruptedException {
        long[] loops = new long[1];
        Thread worker = new Thread(() -> {
            while (running) {
                loops[0]++;
            }
        });
        worker.start();
        running = false;
        worker.join();
        System.out.println("the worker saw the volatile flag and stopped");

        Thread[] threads = new Thread[4];
        for (int number = 0; number < threads.length; number++) {
            threads[number] = new Thread(() -> {
                for (int step = 0; step < 50_000; step++) {
                    volatileCount++;
                    atomicCount.incrementAndGet();
                }
            });
            threads[number].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("volatile int with ++: at most 200000: " + (volatileCount <= 200_000)
                + "; AtomicInteger: " + atomicCount.get());

        AtomicInteger stock = new AtomicInteger(10);
        System.out.println(stock.get() + " " + stock.incrementAndGet() + " " + stock.getAndIncrement() + " "
                + stock.get() + " " + stock.decrementAndGet() + " " + stock.addAndGet(5) + " " + stock.getAndAdd(5)
                + " " + stock.get());
        System.out.println(stock.compareAndSet(21, 0) + " " + stock.get() + " " + stock.compareAndSet(21, 99) + " "
                + stock.get() + " " + stock.updateAndGet(value -> value + 3) + " "
                + stock.accumulateAndGet(4, (current, given) -> current * given) + " " + stock.getAndSet(1) + " "
                + stock);

        AtomicLong total = new AtomicLong(5_000_000_000L);
        AtomicBoolean open = new AtomicBoolean(true);
        AtomicReference<String> status = new AtomicReference<>("NEW");
        System.out.println(total.incrementAndGet() + " " + open.getAndSet(false) + " " + open.get() + " "
                + status.compareAndSet("NEW", "PACKED") + " " + status.get());
    }
}
