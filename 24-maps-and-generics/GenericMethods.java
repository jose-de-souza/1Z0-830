import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Declares methods with type parameters of their own. */
public class GenericMethods {
    static <T> T firstOr(List<T> list, T fallback) {
        return list.isEmpty() ? fallback : list.get(0);
    }

    static <T extends Comparable<T>> T larger(T first, T second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    static <K, V> V read(Map<K, V> map, K key) {
        return map.get(key);
    }

    static <T> List<T> twice(T item) {
        List<T> result = new ArrayList<>();
        result.add(item);
        result.add(item);
        return result;
    }

    public static void main(String[] args) {
        String first = firstOr(List.of("KB-21", "MS-10"), "none");
        Integer fallback = firstOr(new ArrayList<Integer>(), -1);
        System.out.println(first + " " + fallback);

        System.out.println(larger(3, 8) + " " + larger("kb", "MS") + " " + GenericMethods.<Double>larger(2.5, 1.5));

        System.out.println(read(Map.of("KB-21", 10), "KB-21") + " " + twice("x") + " " + twice(7).size());

        List<String> none = GenericMethods.<String>twice(null);
        System.out.println(none);
    }
}
