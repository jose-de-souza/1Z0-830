import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

/** Goes through the method families of Deque, on a full deque and on an empty one. */
public class DequeFamilies {
    static String attempt(String name, Deque<String> deque) {
        try {
            Object result = switch (name) {
                case "removeFirst" -> deque.removeFirst();
                case "pollFirst" -> deque.pollFirst();
                case "getFirst" -> deque.getFirst();
                case "peekFirst" -> deque.peekFirst();
                case "pop" -> deque.pop();
                case "poll" -> deque.poll();
                case "remove" -> deque.remove();
                case "element" -> deque.element();
                default -> deque.peek();
            };
            return name + "=" + result;
        } catch (NoSuchElementException problem) {
            return name + " throws";
        }
    }

    public static void main(String[] args) {
        Deque<String> deque = new ArrayDeque<>();
        deque.addLast("c");
        deque.offerLast("d");
        deque.addFirst("b");
        deque.offerFirst("a");
        deque.add("e");
        deque.offer("f");
        deque.push("start");
        System.out.println(deque + " " + deque.size());

        System.out.println(deque.getFirst() + " " + deque.peekFirst() + " " + deque.element() + " " + deque.peek()
                + " | " + deque.getLast() + " " + deque.peekLast());
        System.out.println(deque.removeFirst() + " " + deque.pollFirst() + " " + deque.remove() + " "
                + deque.poll() + " " + deque.pop() + " | " + deque.removeLast() + " " + deque.pollLast() + " "
                + deque);

        deque.clear();
        String[] names = {"removeFirst", "pollFirst", "getFirst", "peekFirst", "pop", "poll", "remove", "element",
            "peek"};
        StringBuilder line = new StringBuilder();
        for (String name : names) {
            line.append(attempt(name, deque)).append(", ");
        }
        System.out.println(line.substring(0, line.length() - 2));

        Deque<String> letters = new ArrayDeque<>(java.util.List.of("x", "y", "x", "z", "x"));
        letters.removeFirstOccurrence("x");
        letters.removeLastOccurrence("x");
        StringBuilder backwards = new StringBuilder();
        for (Iterator<String> iterator = letters.descendingIterator(); iterator.hasNext();) {
            backwards.append(iterator.next());
        }
        System.out.println(letters + " " + backwards + " " + letters.contains("x"));
    }
}
