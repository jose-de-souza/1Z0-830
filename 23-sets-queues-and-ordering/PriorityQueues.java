import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/** Shows that a priority queue hands out its smallest element first. */
public class PriorityQueues {
    public static void main(String[] args) {
        Queue<Integer> natural = new PriorityQueue<>(List.of(30, 10, 40, 20));
        System.out.print(natural.peek() + " " + natural.size() + ":");
        while (!natural.isEmpty()) {
            System.out.print(" " + natural.poll());
        }
        System.out.println();

        Queue<String> longestFirst = new PriorityQueue<>(Comparator.comparing(String::length).reversed());
        longestFirst.offer("kb");
        longestFirst.offer("monitor");
        longestFirst.offer("dock");
        System.out.println(longestFirst.poll() + " " + longestFirst.poll() + " " + longestFirst.poll() + " "
                + longestFirst.poll());

        Queue<Integer> duplicates = new PriorityQueue<>(List.of(5, 1, 5, 1));
        System.out.println(duplicates.size() + " " + duplicates.poll() + " " + duplicates.poll() + " "
                + duplicates.contains(5));
    }
}
