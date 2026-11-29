// objective: Working with Arrays and Collections
// key: A
// expect: output
// > 4:1:2:3:[2]
import java.util.ArrayDeque;
import java.util.Deque;

public class Q38 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>();
        deque.offerFirst(2);
        deque.push(1);
        deque.offerLast(3);
        deque.add(4);
        System.out.println(deque.removeLast() + ":" + deque.pop() + ":" + deque.peek() + ":" + deque.pollLast() + ":" + deque);
    }
}
