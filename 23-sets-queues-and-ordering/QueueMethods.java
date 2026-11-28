import java.util.ArrayDeque;
import java.util.NoSuchElementException;
import java.util.Queue;

/** Uses a queue with both families of methods. */
public class QueueMethods {
    public static void main(String[] args) {
        Queue<String> orders = new ArrayDeque<>();
        System.out.println(orders.offer("O-1") + " " + orders.add("O-2") + " " + orders.offer("O-3") + " " + orders);
        System.out.println(orders.peek() + " " + orders.element() + " " + orders.size());
        System.out.println(orders.poll() + " " + orders.remove() + " " + orders);
        System.out.println(orders.poll() + " " + orders.poll() + " " + orders.peek() + " " + orders.isEmpty());

        try {
            orders.remove();
        } catch (NoSuchElementException problem) {
            System.out.println("remove() on an empty queue throws");
        }
        try {
            orders.element();
        } catch (NoSuchElementException problem) {
            System.out.println("element() on an empty queue throws");
        }
    }
}
