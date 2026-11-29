// objective: Managing Concurrent Code Execution
// key: C
// expect: output
// > 2 false true false refused
import java.util.concurrent.locks.ReentrantLock;

public class Q41 {
    public static void main(String[] args) throws InterruptedException {
        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        lock.lock();
        boolean[] other = new boolean[1];
        Thread thread = new Thread(() -> other[0] = lock.tryLock());
        thread.start();
        thread.join();
        String text = lock.getHoldCount() + " " + other[0];
        lock.unlock();
        text += " " + lock.isLocked();
        lock.unlock();
        text += " " + lock.isLocked();
        try {
            lock.unlock();
        } catch (IllegalMonitorStateException e) {
            text += " refused";
        }
        System.out.println(text);
    }
}
