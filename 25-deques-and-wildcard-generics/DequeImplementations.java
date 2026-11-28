import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

/** Uses one deque as a stack and one as a queue, and compares ArrayDeque with LinkedList. */
public class DequeImplementations {
    public static void main(String[] args) {
        Deque<String> stack = new ArrayDeque<>();
        Deque<String> queue = new ArrayDeque<>();
        for (String step : List.of("pick", "pack", "label")) {
            stack.push(step);
            queue.offer(step);
        }
        System.out.println(stack + " " + queue);
        System.out.println(stack.pop() + " " + stack.pop() + " | " + queue.poll() + " " + queue.poll());

        LinkedList<String> linked = new LinkedList<>(List.of("a", "b", "c"));
        linked.addFirst("start");
        linked.add(2, "inserted");
        System.out.println(linked + " " + linked.get(1) + " " + linked.peekLast() + " " + linked.indexOf("c"));

        linked.clear();
        linked.add(null);
        System.out.println(linked.size() + " " + linked.peek() + " " + linked.poll() + " " + linked.size() + " "
                + linked.poll());

        try {
            new ArrayDeque<String>().add(null);
        } catch (NullPointerException problem) {
            System.out.println("ArrayDeque rejects null");
        }
    }
}
