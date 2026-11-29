// expect: output
// > 5 7 4 false true 20 20 0
import java.util.concurrent.atomic.AtomicInteger;

public class Q08 {
    public static void main(String[] args) throws Exception {
        AtomicInteger stock = new AtomicInteger(5);
        int a = stock.getAndIncrement();
        int b = stock.incrementAndGet();
        int c = stock.addAndGet(-3);
        boolean d = stock.compareAndSet(5, 50);
        boolean e = stock.compareAndSet(4, 40);
        int f = stock.updateAndGet(value -> value / 2);
        int g = stock.getAndSet(0);
        System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f + " " + g + " " + stock.get());
    }
}
