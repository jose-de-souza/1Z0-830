import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

/** Coordinates a worker so its lifecycle and interruption are observable. */
public final class ThreadLifecycleProbe {
    private final BlockingQueue<String> commands = new ArrayBlockingQueue<>(1);
    private final CountDownLatch started = new CountDownLatch(1);
    private final AtomicBoolean interruptRestored = new AtomicBoolean();

    public Thread newWorker() {
        return Thread.ofPlatform().name("shipment-probe").unstarted(() -> {
            started.countDown();
            try {
                commands.take();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                interruptRestored.set(Thread.currentThread().isInterrupted());
            }
        });
    }

    public void awaitStarted() throws InterruptedException {
        started.await();
    }

    public boolean interruptRestored() {
        return interruptRestored.get();
    }

    public boolean queueEmpty() {
        return commands.isEmpty();
    }
}