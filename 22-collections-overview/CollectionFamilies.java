import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Puts the same four values into a list, a set, a queue and a map. */
public class CollectionFamilies {
    public static void main(String[] args) {
        String[] arrivals = {"KB-21", "MS-10", "KB-21", "CB-7"};

        List<String> list = new ArrayList<>();
        Set<String> set = new LinkedHashSet<>();
        Queue<String> queue = new ArrayDeque<>();
        Map<String, Integer> map = new LinkedHashMap<>();
        for (String sku : arrivals) {
            list.add(sku);
            set.add(sku);
            queue.offer(sku);
            map.put(sku, sku.length());
        }

        System.out.println("list  " + list + " " + list.size() + " " + list.get(2));
        System.out.println("set   " + set + " " + set.size() + " " + set.contains("KB-21"));
        System.out.println("queue " + queue + " " + queue.peek() + " " + queue.poll() + " " + queue);
        System.out.println("map   " + map + " " + map.size() + " " + map.get("CB-7") + " " + map.get("none"));

        Collection<String> any = set;
        System.out.println(any.size() + " " + (list instanceof Collection) + " " + (queue instanceof Collection)
                + " " + (map instanceof Collection) + " " + (map.keySet() instanceof Collection));
    }
}
