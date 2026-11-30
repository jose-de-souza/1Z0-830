// objective: Managing Concurrent Code Execution
// key: B, C
// expect: output
// > 20000 20000
import java.util.concurrent.atomic.AtomicInteger;

public class Q40 {
    static class Locked {
        private int count;

        synchronized void increment() {
            count++;
        }

        synchronized int count() {
            return count;
        }
    }

    static class Atomic {
        private final AtomicInteger count = new AtomicInteger();

        void increment() {
            count.incrementAndGet();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Locked locked = new Locked();
        Atomic atomic = new Atomic();
        Runnable work = () -> {
            for (int i = 0; i < 10_000; i++) {
                locked.increment();
                atomic.increment();
            }
        };
        Thread first = new Thread(work);
        Thread second = new Thread(work);
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println(locked.count() + " " + atomic.count.get());
    }
}
