import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.TreeSet;

/** Uses the Java 21 methods for the first and last element. */
public class SequencedTypes {
    public static void main(String[] args) {
        SequencedCollection<String> list = new ArrayList<>(List.of("b", "c"));
        list.addFirst("a");
        list.addLast("d");
        System.out.println(list + " " + list.getFirst() + " " + list.getLast() + " " + list.reversed());
        System.out.println(list.removeFirst() + " " + list.removeLast() + " " + list);

        SequencedSet<String> set = new LinkedHashSet<>(List.of("a", "b", "c"));
        set.addFirst("c");
        set.addLast("a");
        System.out.println(set + " " + set.reversed());

        SequencedCollection<String> reversed = list.reversed();
        reversed.addFirst("z");
        System.out.println(list + " " + reversed);

        SequencedMap<String, Integer> map = new LinkedHashMap<>();
        map.put("KB-21", 8);
        map.put("MS-10", 3);
        map.putFirst("CB-7", 5);
        System.out.println(map + " " + map.firstEntry() + " " + map.lastEntry() + " " + map.pollFirstEntry() + " " + map);

        SequencedSet<String> sorted = new TreeSet<>(List.of("b", "a", "c"));
        System.out.println(sorted.getFirst() + " " + sorted.reversed());
        try {
            sorted.addFirst("z");
        } catch (UnsupportedOperationException problem) {
            System.out.println("a sorted set decides the position itself");
        }
    }
}
