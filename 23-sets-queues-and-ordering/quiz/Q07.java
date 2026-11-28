// expect: output
// > [4, 2, 1, 3] 42311
import java.util.ArrayDeque;
import java.util.Deque;

public class Q07 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.offer(1);
        deque.push(2);
        deque.offerLast(3);
        deque.addFirst(4);
        System.out.println(deque + " " + deque.pop() + deque.poll() + deque.pollLast() + deque.peek()
                + deque.peekLast());
    }
}
