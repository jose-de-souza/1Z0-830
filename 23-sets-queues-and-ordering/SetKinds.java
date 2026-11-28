import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Compares the three set classes and uses sets for union, intersection and difference. */
public class SetKinds {
    public static void main(String[] args) {
        List<String> arrivals = List.of("MS-10", "KB-21", "CB-7", "KB-21", "MS-10");

        Set<String> hashed = new HashSet<>(arrivals);
        Set<String> linked = new LinkedHashSet<>(arrivals);
        Set<String> sorted = new TreeSet<>(arrivals);
        System.out.println(hashed.size() + " " + linked + " " + sorted);
        System.out.println(hashed.equals(linked) + " " + linked.equals(sorted) + " " + linked.add("CB-7") + " "
                + linked.add("HD-5") + " " + linked.remove("MS-10") + " " + linked);

        Set<String> warehouse = new TreeSet<>(List.of("A", "B", "C", "D"));
        Set<String> shop = new TreeSet<>(List.of("C", "D", "E"));

        Set<String> union = new TreeSet<>(warehouse);
        union.addAll(shop);
        Set<String> intersection = new TreeSet<>(warehouse);
        intersection.retainAll(shop);
        Set<String> difference = new TreeSet<>(warehouse);
        difference.removeAll(shop);
        System.out.println(union + " " + intersection + " " + difference + " " + warehouse);
    }
}
