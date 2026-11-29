// expect: output
// > true true false false woken false
public class Q05 {
    public static void main(String[] args) {
        Thread self = Thread.currentThread();
        self.interrupt();
        String flags = self.isInterrupted() + " " + Thread.interrupted() + " " + Thread.interrupted() + " "
                + self.isInterrupted();
        self.interrupt();
        try {
            Thread.sleep(1_000);
            flags += " slept";
        } catch (InterruptedException interrupted) {
            flags += " woken " + self.isInterrupted();
        }
        System.out.println(flags);
    }
}
