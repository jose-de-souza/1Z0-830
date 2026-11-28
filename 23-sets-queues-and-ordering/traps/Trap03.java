// expect: output
// > [10, 20, 40, 30]
import java.util.PriorityQueue;
import java.util.Queue;

public class Trap03 {
    public static void main(String[] args) {
        Queue<Integer> weights = new PriorityQueue<>();
        weights.offer(30);
        weights.offer(10);
        weights.offer(40);
        weights.offer(20);
        System.out.println(weights);
    }
}
