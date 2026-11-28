import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/** Compares the order in which implementations hand out their elements, and which of them accept null. */
public class OrderAndNull {
    static String acceptsNull(Collection<String> collection) {
        try {
            collection.add(null);
            return "null accepted";
        } catch (NullPointerException problem) {
            return "null rejected";
        }
    }

    public static void main(String[] args) {
        List<String> arrivals = List.of("MS-10", "KB-21", "CB-7", "KB-21");
        System.out.println("ArrayList     " + new ArrayList<>(arrivals));
        System.out.println("LinkedHashSet " + new LinkedHashSet<>(arrivals));
        System.out.println("TreeSet       " + new TreeSet<>(arrivals));
        System.out.println("ArrayDeque    " + new ArrayDeque<>(arrivals));
        System.out.println("HashSet       " + new HashSet<>(arrivals).size() + " elements, order not specified");

        System.out.println("ArrayList     " + acceptsNull(new ArrayList<>()));
        System.out.println("HashSet       " + acceptsNull(new HashSet<>()));
        System.out.println("LinkedHashSet " + acceptsNull(new LinkedHashSet<>()));
        System.out.println("TreeSet       " + acceptsNull(new TreeSet<>()));
        System.out.println("ArrayDeque    " + acceptsNull(new ArrayDeque<>()));

        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put(null, 1);
        hashMap.put("KB-21", null);
        System.out.println("HashMap       " + hashMap.get(null) + " " + hashMap.get("KB-21") + " " + hashMap.size());
        try {
            new TreeMap<String, Integer>().put(null, 1);
        } catch (NullPointerException problem) {
            System.out.println("TreeMap       null key rejected");
        }
    }
}
