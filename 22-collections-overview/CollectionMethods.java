import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

/** Uses the methods that every Collection has, on a list and on a set. */
public class CollectionMethods {
    static void exercise(String label, Collection<String> items) {
        System.out.print(label + ": " + items.add("a") + " " + items.add("b") + " " + items.add("a"));
        System.out.print(" " + items + " " + items.size() + " " + items.contains("b"));
        System.out.print(" " + items.remove("a") + " " + items.remove("x") + " " + items);
        System.out.print(" " + items.addAll(List.of("c", "d")) + " " + items.containsAll(List.of("b", "d")));
        System.out.print(" " + items.removeAll(List.of("b", "x")) + " " + items.retainAll(List.of("a", "c", "d")));
        System.out.println(" " + items + " " + items.removeIf(item -> item.equals("d")) + " " + items);
    }

    public static void main(String[] args) {
        exercise("list", new ArrayList<>());
        exercise("set ", new LinkedHashSet<>());

        Collection<String> items = new ArrayList<>(List.of("x", "y"));
        for (String item : items) {
            System.out.print(item + " ");
        }
        Object[] array = items.toArray();
        items.clear();
        System.out.println(array.length + " " + items.isEmpty());
    }
}
