import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Shows the collections that cannot be changed and what their factories reject. */
public class UnsupportedOperations {
    public static void main(String[] args) {
        List<String> list = List.of("a", "b");
        Set<String> set = Set.of("a", "b");
        Map<String, Integer> map = Map.of("a", 1, "b", 2);
        System.out.println(list.size() + " " + set.contains("a") + " " + map.get("b"));

        try {
            set.add("c");
        } catch (UnsupportedOperationException problem) {
            System.out.println("Set.of: add rejected");
        }
        try {
            map.put("c", 3);
        } catch (UnsupportedOperationException problem) {
            System.out.println("Map.of: put rejected");
        }
        try {
            Iterator<String> iterator = list.iterator();
            iterator.next();
            iterator.remove();
        } catch (UnsupportedOperationException problem) {
            System.out.println("List.of: iterator.remove rejected");
        }

        String duplicate = "a";
        try {
            Set.of("a", duplicate);
        } catch (IllegalArgumentException problem) {
            System.out.println("Set.of: " + problem.getMessage());
        }
        try {
            Map.of("a", 1, duplicate, 2);
        } catch (IllegalArgumentException problem) {
            System.out.println("Map.of: " + problem.getMessage());
        }

        List<String> source = new ArrayList<>(List.of("a", "b", "a"));
        Set<String> snapshot = Set.copyOf(source);
        Collection<String> view = Collections.unmodifiableCollection(source);
        source.add("c");
        System.out.println(snapshot.size() + " " + view.size());
    }
}
