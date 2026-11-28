import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Compares the three map classes and navigates a TreeMap. */
public class MapKinds {
    public static void main(String[] args) {
        Map<String, Integer> linked = new LinkedHashMap<>();
        linked.put("MS-10", 4);
        linked.put("KB-21", 10);
        linked.put("CB-7", 3);
        linked.put("MS-10", 5);
        TreeMap<String, Integer> sorted = new TreeMap<>(linked);
        Map<String, Integer> hashed = new HashMap<>(linked);
        System.out.println(linked + " " + sorted + " " + hashed.equals(sorted) + " " + hashed.size());

        System.out.println(sorted.firstKey() + " " + sorted.lastKey() + " " + sorted.firstEntry() + " "
                + sorted.floorKey("D") + " " + sorted.ceilingKey("D") + " " + sorted.higherKey("MS-10"));
        System.out.println(sorted.headMap("KB-21") + " " + sorted.tailMap("KB-21") + " "
                + sorted.descendingMap());
        System.out.println(sorted.pollFirstEntry() + " " + sorted);

        Map<String, Integer> fixed = Map.of("A", 1, "B", 2);
        Map<String, Integer> fromEntries = Map.ofEntries(Map.entry("A", 1), Map.entry("B", 2));
        Map<String, Integer> copy = Map.copyOf(linked);
        System.out.println(fixed.equals(fromEntries) + " " + copy.size() + " " + copy.get("MS-10"));
        try {
            fixed.put("C", 3);
        } catch (UnsupportedOperationException problem) {
            System.out.println("Map.of cannot be changed");
        }
    }
}
