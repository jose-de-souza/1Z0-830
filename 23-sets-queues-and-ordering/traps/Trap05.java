// expect: output
// > O-3 [O-2, O-1]
import java.util.ArrayDeque;
import java.util.Deque;

public class Trap05 {
    public static void main(String[] args) {
        Deque<String> orders = new ArrayDeque<>();
        orders.push("O-1");
        orders.push("O-2");
        orders.push("O-3");
        System.out.println(orders.poll() + " " + orders);
    }
}
