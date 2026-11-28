// expect: output
// > [10, 20, 30, 40]
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

public class Trap03Fixed {
    public static void main(String[] args) {
        Queue<Integer> weights = new PriorityQueue<>();
        weights.offer(30);
        weights.offer(10);
        weights.offer(40);
        weights.offer(20);
        List<Integer> inOrder = new ArrayList<>();
        while (!weights.isEmpty()) {
            inOrder.add(weights.poll());
        }
        System.out.println(inOrder);
    }
}
