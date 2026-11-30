// objective: Managing Concurrent Code Execution
// key: A, B
// expect: output
// > true true false false false
public class Q32 {
    public static void main(String[] args) {
        boolean a = new Thread(() -> { }).getState() == Thread.State.NEW;
        boolean b = Thread.ofVirtual().unstarted(() -> { }).isDaemon();
        boolean c = Thread.ofPlatform().unstarted(() -> { }).isVirtual();
        Thread.currentThread().interrupt();
        boolean d = Thread.interrupted() && Thread.currentThread().isInterrupted();
        boolean e = new Thread(() -> { }).isAlive();
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
