// expect: output
// > locked
import java.util.concurrent.locks.ReentrantLock;

public class Trap04Fixed {
    public static void main(String[] args) throws Exception {
        ReentrantLock lock = new ReentrantLock();
        if (lock.tryLock()) {
            try {
                System.out.println("locked");
            } finally {
                lock.unlock();
            }
        }
    }
}
