// expect: output
// > 0 1
import java.util.Deque;
import java.util.LinkedList;

public class Trap06 {
    public static void main(String[] args) {
        Deque<String> orders = new LinkedList<>();
        orders.add(null);
        orders.add("O-2");
        int served = 0;
        while (orders.poll() != null) {
            served++;
        }
        System.out.println(served + " " + orders.size());
    }
}
