// expect: output
// > 2 0
import java.util.Deque;
import java.util.LinkedList;

public class Trap06Fixed {
    public static void main(String[] args) {
        Deque<String> orders = new LinkedList<>();
        orders.add(null);
        orders.add("O-2");
        int served = 0;
        while (!orders.isEmpty()) {
            orders.poll();
            served++;
        }
        System.out.println(served + " " + orders.size());
    }
}
