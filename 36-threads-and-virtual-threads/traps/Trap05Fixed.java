// expect: output
// > stopping
// > true
public class Trap05Fixed {
    public static void main(String[] args) throws InterruptedException {
        boolean[] flagAfterCatch = new boolean[1];
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException interrupted) {
                System.out.println("stopping");
                Thread.currentThread().interrupt();
            }
            flagAfterCatch[0] = Thread.currentThread().isInterrupted();
        });
        worker.start();
        worker.interrupt();
        worker.join();
        System.out.println(flagAfterCatch[0]);
    }
}
