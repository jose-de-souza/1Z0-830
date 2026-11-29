/** Shows sleep, and the difference between daemon threads and other threads. */
public class SleepAndDaemon {
    public static void main(String[] args) throws InterruptedException {
        long start = System.nanoTime();
        Thread.sleep(50);
        long millis = (System.nanoTime() - start) / 1_000_000;
        System.out.println("slept at least 50 ms: " + (millis >= 50));

        Thread user = new Thread(() -> { });
        Thread daemon = new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        daemon.setDaemon(true);
        System.out.println(user.isDaemon() + " " + daemon.isDaemon() + " " + Thread.currentThread().isDaemon());

        daemon.start();
        try {
            daemon.setDaemon(false);
        } catch (IllegalThreadStateException problem) {
            System.out.println("daemon status cannot change after start");
        }

        Thread child = new Thread(() -> { });
        Thread[] grandchild = new Thread[1];
        Thread daemonParent = new Thread(() -> grandchild[0] = new Thread(() -> { }));
        daemonParent.setDaemon(true);
        daemonParent.start();
        daemonParent.join();
        System.out.println(child.isDaemon() + " " + grandchild[0].isDaemon());

        System.out.println("main ends; the sleeping daemon does not keep the JVM alive");
    }
}
