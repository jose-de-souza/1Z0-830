// expect: output
// > null 2 null 4 null 6 7
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;

public class Q02 {
    public static void main(String[] args) {
        Deque<String> empty = new ArrayDeque<>();
        for (int attempt = 1; attempt <= 7; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> empty.poll();
                    case 2 -> empty.pop();
                    case 3 -> empty.peekLast();
                    case 4 -> empty.getFirst();
                    case 5 -> empty.pollFirst();
                    case 6 -> empty.element();
                    default -> empty.removeLast();
                };
                System.out.print(result + " ");
            } catch (NoSuchElementException problem) {
                System.out.print(attempt + " ");
            }
        }
        System.out.println();
    }
}
