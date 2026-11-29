// expect: throws java.lang.IllegalMonitorStateException
// > locked
import java.util.concurrent.locks.ReentrantLock;

public class Trap04 {
    public static void main(String[] args) throws Exception {
        ReentrantLock lock = new ReentrantLock();
        if (lock.tryLock()) {
            System.out.println("locked");
            lock.unlock();
        }
        lock.unlock();
    }
}
