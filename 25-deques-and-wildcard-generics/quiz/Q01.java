// expect: output
// > [4, 2, 1, 3, 5] 454232
import java.util.ArrayDeque;
import java.util.Deque;

public class Q01 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.add(1);
        deque.push(2);
        deque.offer(3);
        deque.offerFirst(4);
        deque.addLast(5);
        System.out.println(deque + " " + deque.peek() + deque.pollLast() + deque.pop() + deque.remove()
                + deque.peekLast() + deque.size());
    }
}
