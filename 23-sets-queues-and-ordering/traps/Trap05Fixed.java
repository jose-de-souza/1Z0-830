// expect: output
// > O-1 [O-2, O-3]
import java.util.ArrayDeque;
import java.util.Deque;

public class Trap05Fixed {
    public static void main(String[] args) {
        Deque<String> orders = new ArrayDeque<>();
        orders.offer("O-1");
        orders.offer("O-2");
        orders.offer("O-3");
        System.out.println(orders.poll() + " " + orders);
    }
}
