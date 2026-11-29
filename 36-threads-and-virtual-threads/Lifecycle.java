import java.util.concurrent.CountDownLatch;

/** Takes one thread through its states. */
public class Lifecycle {
    static void awaitState(Thread thread, Thread.State state) {
        while (thread.getState() != state) {
            Thread.onSpinWait();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        CountDownLatch release = new CountDownLatch(1);
        Object lock = new Object();

        Thread waiter = new Thread(() -> {
            try {
                release.await();
                Thread.sleep(60_000);
            } catch (InterruptedException interrupted) {
                synchronized (lock) {
                    System.out.println("the worker holds the lock for a moment");
                }
            }
        }, "waiter");

        System.out.println("created:      " + waiter.getState() + " " + waiter.isAlive());
        waiter.start();
        awaitState(waiter, Thread.State.WAITING);
        System.out.println("await():      " + waiter.getState() + " " + waiter.isAlive());

        release.countDown();
        awaitState(waiter, Thread.State.TIMED_WAITING);
        System.out.println("sleep(60000): " + waiter.getState());

        synchronized (lock) {
            waiter.interrupt();
            awaitState(waiter, Thread.State.BLOCKED);
            System.out.println("wants a lock: " + waiter.getState());
        }
        waiter.join();
        System.out.println("finished:     " + waiter.getState() + " " + waiter.isAlive());
        System.out.println("main itself:  " + Thread.currentThread().getState());

        try {
            waiter.start();
        } catch (IllegalThreadStateException problem) {
            System.out.println("a thread cannot be started twice");
        }
    }
}
