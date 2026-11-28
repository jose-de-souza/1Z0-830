// expect: output
// > O-1
// > null
import java.util.ArrayDeque;
import java.util.Queue;

public class Trap04Fixed {
    public static void main(String[] args) {
        Queue<String> orders = new ArrayDeque<>();
        orders.offer("O-1");
        System.out.println(orders.poll());
        System.out.println(orders.poll());
    }
}
