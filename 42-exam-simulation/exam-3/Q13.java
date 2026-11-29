// objective: Working with Arrays and Collections
// key: A, C, E
// expect: output
// > true false true false true
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

public class Q13 {
    public static void main(String[] args) {
        Deque<Integer> deque = new ArrayDeque<>(List.of(1, 2, 3));
        boolean a = deque.peekFirst() == 1 && deque.peekLast() == 3;
        boolean b = deque.poll() == 3;
        boolean c = new ArrayDeque<Integer>().poll() == null;
        boolean d = new ArrayDeque<Integer>().peek() != null;
        boolean e = new PriorityQueue<>(List.of(3, 1, 2)).poll() == 1;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
