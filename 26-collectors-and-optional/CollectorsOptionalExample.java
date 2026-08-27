import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Demonstrates composed collectors, duplicate-map keys, and Optional fallback. */
public class CollectorsOptionalExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
        * was sent to another method.
     */
	public static void main(String[] args) {
        List<String> words = List.of("ant", "ape", "bear", "bee", "cat", "ant");

        Map<Character, Long> countsByInitial = words.stream().collect(Collectors.groupingBy(
                word -> word.charAt(0), LinkedHashMap::new, Collectors.counting()));
        Map<Integer, List<String>> uppercaseByLength = words.stream().collect(Collectors.groupingBy(
                String::length, LinkedHashMap::new,
                Collectors.mapping(String::toUpperCase, Collectors.toList())));
        Map<Boolean, Long> partitionCounts = words.stream().collect(Collectors.partitioningBy(
                word -> word.length() == 3, Collectors.counting()));
        Map<Character, Map<Integer, Long>> nestedCounts = words.stream().collect(Collectors.groupingBy(
                word -> word.charAt(0), LinkedHashMap::new,
                Collectors.groupingBy(String::length, LinkedHashMap::new, Collectors.counting())));

        System.out.println("grouping/counting=" + countsByInitial);
        System.out.println("grouping/mapping=" + uppercaseByLength);
        System.out.println("partitioning/counting=" + partitionCounts);
        System.out.println("nested=" + nestedCounts);

        try {
            words.stream().collect(Collectors.toMap(String::length, word -> word));
        } catch (IllegalStateException exception) {
            System.out.println("toMap duplicate key=" + exception.getClass().getSimpleName());
        }

        Map<Integer, String> mergedByLength = words.stream().collect(Collectors.toMap(
                String::length, word -> word, (left, right) -> left + "/" + right,
                LinkedHashMap::new));
        System.out.println("toMap merged=" + mergedByLength);

        var joined = words.stream().collect(Collectors.joining(","));
		// Empty source produces an empty Optional, so orElse supplies none.
		var first = List.<String>of().stream().findFirst().orElse("none");
        System.out.println("joined=" + joined);
        System.out.println("optional=" + first);
	}
}