// expect: output
// > stopping
// > false
public class Trap05 {
    public static void main(String[] args) throws InterruptedException {
        boolean[] flagAfterCatch = new boolean[1];
        Thread worker = new Thread(() -> {
            try {
                Thread.sleep(60_000);
            } catch (InterruptedException interrupted) {
                System.out.println("stopping");
            }
            flagAfterCatch[0] = Thread.currentThread().isInterrupted();
        });
        worker.start();
        worker.interrupt();
        worker.join();
        System.out.println(flagAfterCatch[0]);
    }
}
