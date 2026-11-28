// expect: throws java.util.NoSuchElementException
// > aabbnullnull
import java.util.ArrayDeque;
import java.util.Queue;

public class Q06 {
    public static void main(String[] args) {
        Queue<String> queue = new ArrayDeque<>();
        queue.offer("a");
        queue.add("b");
        System.out.println(queue.peek() + queue.poll() + queue.element() + queue.remove() + queue.poll()
                + queue.peek());
        System.out.println(queue.element());
    }
}
