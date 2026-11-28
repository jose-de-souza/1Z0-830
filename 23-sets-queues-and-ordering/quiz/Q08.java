// expect: output
// > c c a bb 2
import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;

public class Q08 {
    public static void main(String[] args) {
        Queue<String> queue = new PriorityQueue<>(Comparator.comparing(String::length)
                .thenComparing(Comparator.reverseOrder()));
        for (String word : new String[] {"bb", "a", "ccc", "aa", "c"}) {
            queue.offer(word);
        }
        System.out.println(queue.peek() + " " + queue.poll() + " " + queue.poll() + " " + queue.poll() + " "
                + queue.size());
    }
}
