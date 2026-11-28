import java.util.ArrayDeque;
import java.util.Deque;

/** Uses a deque from both ends, and as a stack. */
public class DequeEnds {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.offerFirst(2);
        deque.offerLast(3);
        deque.addFirst(1);
        deque.addLast(4);
        System.out.println(deque + " " + deque.peekFirst() + " " + deque.peekLast());
        System.out.println(deque.pollFirst() + " " + deque.pollLast() + " " + deque);

        Deque<String> stack = new ArrayDeque<>();
        stack.push("first");
        stack.push("second");
        stack.push("third");
        System.out.println(stack + " " + stack.peek() + " " + stack.pop() + " " + stack.pop() + " " + stack);

        Deque<String> queue = new ArrayDeque<>();
        queue.offer("first");
        queue.offer("second");
        queue.push("urgent");
        System.out.println(queue + " " + queue.poll() + " " + queue.pollLast());
    }
}
