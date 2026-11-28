// expect: throws java.lang.NullPointerException
// > 3nullb
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedList;

public class Q03 {
    static String fill(Deque<String> deque) {
        deque.offer("a");
        deque.push(null);
        deque.offer("b");
        return deque.size() + "" + deque.peek() + deque.peekLast();
    }

    public static void main(String[] args) {
        System.out.println(fill(new LinkedList<>()));
        System.out.println(fill(new ArrayDeque<>()));
    }
}
