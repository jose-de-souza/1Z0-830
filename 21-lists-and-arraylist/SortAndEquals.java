import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Sorts lists and compares them. */
public class SortAndEquals {
    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("kb", "MS", "10", "9"));
        Collections.sort(codes);
        System.out.println(codes);

        List<Integer> quantities = new ArrayList<>(List.of(8, 3, 5));
        quantities.sort(null);
        System.out.println(quantities + " " + Collections.binarySearch(quantities, 5)
                + " " + Collections.binarySearch(quantities, 4));
        Collections.reverse(quantities);
        System.out.println(quantities);

        List<String> first = new ArrayList<>(List.of("A", "B"));
        List<String> second = List.of("A", "B");
        List<String> third = Arrays.asList("B", "A");
        System.out.println(first.equals(second) + " " + (first == second) + " " + first.equals(third)
                + " " + (first.hashCode() == second.hashCode()));

        try {
            Collections.sort(second);
        } catch (UnsupportedOperationException problem) {
            System.out.println("an immutable list cannot be sorted");
        }
    }
}
