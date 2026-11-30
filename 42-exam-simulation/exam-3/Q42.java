// objective: Managing Concurrent Code Execution
// key: A
// expect: output
// > 5 7 false true 20 20 0
import java.util.concurrent.atomic.AtomicInteger;

public class Q42 {
    public static void main(String[] args) {
        AtomicInteger number = new AtomicInteger(5);
        int a = number.getAndIncrement();
        int b = number.incrementAndGet();
        boolean c = number.compareAndSet(5, 10);
        boolean d = number.compareAndSet(7, 10);
        int e = number.updateAndGet(value -> value * 2);
        int f = number.getAndAdd(-20);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f + " " + number);
    }
}
