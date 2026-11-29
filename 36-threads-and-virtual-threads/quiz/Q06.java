// expect: output
// > BfalseCD
import java.util.concurrent.CountDownLatch;

public class Q06 {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        StringBuilder log = new StringBuilder();
        Thread worker = new Thread(() -> {
            ready.countDown();
            try {
                Thread.sleep(60_000);
                log.append("A");
            } catch (InterruptedException interrupted) {
                log.append("B").append(Thread.currentThread().isInterrupted());
            } finally {
                log.append("C");
            }
            log.append("D");
        });
        worker.start();
        ready.await();
        worker.interrupt();
        worker.join();
        System.out.println(log);
    }
}
