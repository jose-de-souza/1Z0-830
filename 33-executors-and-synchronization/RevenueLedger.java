import java.util.concurrent.locks.ReentrantLock;

/** Protects captured revenue with an explicit lock. */
public final class RevenueLedger {
    private final ReentrantLock lock = new ReentrantLock();
    private int totalCents;

    public void add(int amountCents) {
        lock.lock();
        try {
            totalCents += amountCents;
        } finally {
            lock.unlock();
        }
    }

    public int totalCents() {
        lock.lock();
        try {
            return totalCents;
        } finally {
            lock.unlock();
        }
    }
}