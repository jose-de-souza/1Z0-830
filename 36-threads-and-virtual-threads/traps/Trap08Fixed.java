// expect: output
// > working
public class Trap08Fixed {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = Thread.ofPlatform().daemon(false).unstarted(() -> System.out.println("working"));
        worker.start();
        worker.join();
    }
}
