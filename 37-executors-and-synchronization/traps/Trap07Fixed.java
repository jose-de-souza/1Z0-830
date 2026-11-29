// expect: output
// > 4 of 4
import java.util.ArrayDeque;
import java.util.List;
import java.util.Queue;

public class Trap07Fixed {
    public static void main(String[] args) throws Exception {
        Queue<String> orders = new ArrayDeque<>(List.of("O-1", "O-2", "O-3"));
        int handled = 0;
        while (!orders.isEmpty()) {
            String order = orders.poll();
            if (order.equals("O-1")) {
                orders.add("O-4");
            }
            handled++;
        }
        System.out.println(handled + " of " + handled);
    }
}
