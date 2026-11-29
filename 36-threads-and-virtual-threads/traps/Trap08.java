// expect: throws java.lang.IllegalArgumentException
public class Trap08 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = Thread.ofVirtual().unstarted(() -> System.out.println("working"));
        worker.setDaemon(false);
        worker.start();
        worker.join();
    }
}
