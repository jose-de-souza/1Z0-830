import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Compares the lists that cannot be changed, or cannot be changed fully. */
public class FixedLists {
    static String attempt(List<String> list, String action) {
        try {
            switch (action) {
                case "set" -> list.set(0, "changed");
                case "add" -> list.add("added");
                default -> list.remove(0);
            }
            return action + " ok";
        } catch (UnsupportedOperationException problem) {
            return action + " rejected";
        }
    }

    public static void main(String[] args) {
        String[] array = {"A", "B"};
        List<String> backed = Arrays.asList(array);
        System.out.println(attempt(backed, "set") + ", " + attempt(backed, "add") + ", " + attempt(backed, "remove"));
        array[1] = "written to the array";
        System.out.println(backed + " " + array[0]);

        List<String> immutable = List.of("A", "B");
        System.out.println(attempt(immutable, "set") + ", " + attempt(immutable, "add") + ", "
                + attempt(immutable, "remove"));

        List<String> source = new ArrayList<>(List.of("A", "B"));
        List<String> view = Collections.unmodifiableList(source);
        List<String> snapshot = List.copyOf(source);
        System.out.println(attempt(view, "set") + ", " + attempt(view, "add"));
        source.add("C");
        System.out.println(view + " " + snapshot);

        System.out.println(Arrays.asList("A", null) + " " + new ArrayList<>(Arrays.asList("A", null)).contains(null));
        try {
            List.of("A", null);
        } catch (NullPointerException problem) {
            System.out.println("List.of rejects null");
        }
        try {
            System.out.println(immutable.contains(null));
        } catch (NullPointerException problem) {
            System.out.println("List.of rejects even the question");
        }
    }
}
