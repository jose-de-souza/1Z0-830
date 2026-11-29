// expect: output
// > 0 15 false TERMINATED
import java.util.concurrent.atomic.AtomicInteger;

public class Q04 {
    public static void main(String[] args) throws InterruptedException {
        AtomicInteger packed = new AtomicInteger();
        Thread first = new Thread(() -> packed.addAndGet(10));
        Thread second = new Thread(() -> packed.addAndGet(5));
        int beforeStart = packed.get();
        first.start();
        second.start();
        first.join();
        second.join();
        System.out.println(beforeStart + " " + packed.get() + " " + first.isAlive() + " " + second.getState());
    }
}
