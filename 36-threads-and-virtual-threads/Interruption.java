import java.util.concurrent.CountDownLatch;

/** Shows what interrupt() does to a thread that is waiting and to one that is running. */
public class Interruption {
    public static void main(String[] args) throws InterruptedException {
        Thread self = Thread.currentThread();
        System.out.println(self.isInterrupted());
        self.interrupt();
        System.out.println(self.isInterrupted() + " " + self.isInterrupted());
        System.out.println(Thread.interrupted() + " " + Thread.interrupted() + " " + self.isInterrupted());

        self.interrupt();
        try {
            Thread.sleep(60_000);
            System.out.println("not reached");
        } catch (InterruptedException interrupted) {
            System.out.println("sleep threw at once; the flag is now " + self.isInterrupted());
        }

        CountDownLatch sleeping = new CountDownLatch(1);
        String[] report = new String[2];
        Thread sleeper = new Thread(() -> {
            sleeping.countDown();
            try {
                Thread.sleep(60_000);
                report[0] = "slept the whole minute";
            } catch (InterruptedException interrupted) {
                report[0] = "woken; flag " + Thread.currentThread().isInterrupted();
                Thread.currentThread().interrupt();
                report[1] = "restored; flag " + Thread.currentThread().isInterrupted();
            }
        });
        sleeper.start();
        sleeping.await();
        sleeper.interrupt();
        sleeper.join();
        System.out.println(report[0] + " | " + report[1]);

        long[] counted = new long[1];
        Thread counter = new Thread(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                counted[0]++;
            }
        });
        counter.start();
        counter.interrupt();
        counter.join();
        System.out.println("the busy thread saw the flag and stopped: " + (counted[0] >= 0));
    }
}
