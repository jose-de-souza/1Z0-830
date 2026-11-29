import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/** Creates virtual threads and compares them with platform threads. */
public class VirtualThreads {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> { };
        Thread platform = Thread.ofPlatform().name("platform-1").unstarted(task);
        Thread virtual = Thread.ofVirtual().name("virtual-1").unstarted(task);
        Thread unnamed = Thread.ofVirtual().unstarted(task);
        Thread quick = Thread.startVirtualThread(task);
        quick.join();

        System.out.println(platform.isVirtual() + " " + virtual.isVirtual() + " " + quick.isVirtual());
        System.out.println(platform.isDaemon() + " " + virtual.isDaemon() + " [" + unnamed.getName() + "] "
                + virtual.getName() + " " + virtual.getState());
        try {
            virtual.setDaemon(false);
        } catch (IllegalArgumentException problem) {
            System.out.println("a virtual thread is always a daemon thread");
        }

        AtomicInteger finished = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();
        for (int number = 0; number < 10_000; number++) {
            threads.add(Thread.ofVirtual().start(() -> {
                try {
                    Thread.sleep(10);
                    finished.incrementAndGet();
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("10,000 virtual threads slept and finished: " + finished.get());

        AtomicInteger viaExecutor = new AtomicInteger();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int number = 0; number < 100; number++) {
                executor.submit(() -> {
                    if (Thread.currentThread().isVirtual()) {
                        viaExecutor.incrementAndGet();
                    }
                });
            }
        }
        System.out.println("one new virtual thread per task: " + viaExecutor.get());
    }
}
