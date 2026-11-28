// expect: output
// > [R-0 urgent, R-1, R-2, R-3] R-0 urgent R-3
// > [R-1, R-0 urgent] [R-2, R-3]
// > R-0 urgent [R-1, R-2, R-3]
// > 3 1 [R-1, R-2, R-3, R-0 urgent] null
// > 1530.0 1200 3 [0.5, 250, 1200, 80] 1530.5 null
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.List;

public class ReturnsDesk {
    static double totalWeight(Collection<? extends Number> weights) {
        double total = 0;
        for (Number weight : weights) {
            total += weight.doubleValue();
        }
        return total;
    }

    static <T> int moveAll(Deque<? extends T> from, Collection<? super T> to) {
        int moved = 0;
        while (!from.isEmpty()) {
            to.add(from.pollFirst());
            moved++;
        }
        return moved;
    }

    static <T extends Comparable<? super T>> T greatest(Collection<? extends T> items) {
        T greatest = null;
        for (T item : items) {
            if (greatest == null || item.compareTo(greatest) > 0) {
                greatest = item;
            }
        }
        return greatest;
    }

    public static void main(String[] args) {
        Deque<String> waiting = new ArrayDeque<>();
        waiting.offerLast("R-1");
        waiting.offerLast("R-2");
        waiting.offerFirst("R-0 urgent");
        waiting.addLast("R-3");
        System.out.println(waiting + " " + waiting.peekFirst() + " " + waiting.peekLast());

        Deque<String> done = new ArrayDeque<>();
        done.push(waiting.pollFirst());
        done.push(waiting.pollFirst());
        System.out.println(done + " " + waiting);

        waiting.addFirst(done.pop());
        System.out.println(done.peek() + " " + waiting);

        List<Object> archive = new ArrayList<>();
        System.out.println(moveAll(waiting, archive) + " " + moveAll(done, archive) + " " + archive + " "
                + waiting.pollFirst());

        Deque<Integer> grams = new ArrayDeque<>(List.of(250, 1200, 80));
        List<Number> allWeights = new ArrayList<>(List.of(0.5));
        System.out.println(totalWeight(grams) + " " + greatest(grams) + " " + moveAll(grams, allWeights) + " "
                + allWeights + " " + totalWeight(allWeights) + " " + greatest(grams));
    }
}
