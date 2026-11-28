// expect: throws java.util.NoSuchElementException
// > O-1
import java.util.ArrayDeque;
import java.util.Queue;

public class Trap04 {
    public static void main(String[] args) {
        Queue<String> orders = new ArrayDeque<>();
        orders.offer("O-1");
        System.out.println(orders.remove());
        System.out.println(orders.remove());
    }
}
