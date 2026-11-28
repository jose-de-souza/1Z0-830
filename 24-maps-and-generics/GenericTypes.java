import java.util.ArrayList;
import java.util.List;

/** Declares classes with type parameters and uses them with different type arguments. */
public class GenericTypes {
    static class Box<T> {
        private T content;

        Box(T content) {
            this.content = content;
        }

        T open() {
            return content;
        }

        void replace(T newContent) {
            content = newContent;
        }
    }

    record Pair<A, B>(A first, B second) {
        Pair<B, A> swapped() {
            return new Pair<>(second, first);
        }
    }

    static class Ranking<T extends Comparable<T>> {
        private final List<T> items = new ArrayList<>();

        void add(T item) {
            items.add(item);
        }

        T best() {
            T best = items.get(0);
            for (T item : items) {
                if (item.compareTo(best) > 0) {
                    best = item;
                }
            }
            return best;
        }
    }

    public static void main(String[] args) {
        Box<String> label = new Box<>("fragile");
        Box<Integer> weight = new Box<>(12);
        String text = label.open();
        int kilograms = weight.open();
        label.replace("heavy");
        System.out.println(text + " " + label.open() + " " + (kilograms + 1));

        Pair<String, Integer> line = new Pair<>("KB-21", 2);
        Pair<Integer, String> swapped = line.swapped();
        System.out.println(line + " " + swapped.first() + " " + swapped.second().length());

        Ranking<String> codes = new Ranking<>();
        codes.add("KB-21");
        codes.add("MS-10");
        codes.add("CB-7");
        System.out.println(codes.best() + " " + (label.getClass() == weight.getClass()));
    }
}
