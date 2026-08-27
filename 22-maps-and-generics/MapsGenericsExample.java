import java.util.LinkedHashMap;
import java.util.Map;
/** Demonstrates typed map lookup, conditional updates, computation, and merging. */
public class MapsGenericsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
        * was sent to another method.
     */
	public static void main(String[] args) {
        Map<String, Integer> scores = new LinkedHashMap<>();
        System.out.println("put Ada previous=" + scores.put("Ada", 10));
        System.out.println("read Ada=" + read(scores, "Ada"));
        System.out.println("getOrDefault missing=" + scores.getOrDefault("Missing", -1));
        System.out.println("putIfAbsent Ada=" + scores.putIfAbsent("Ada", 99));
        System.out.println("putIfAbsent Grace=" + scores.putIfAbsent("Grace", 8));

        System.out.println("replace Ada previous=" + scores.replace("Ada", 11));
        System.out.println("replace missing=" + scores.replace("Missing", 1));
        System.out.println("conditional replace Ada=" + scores.replace("Ada", 11, 12));
        scores.replaceAll((name, score) -> score + 1);
        System.out.println("after replaceAll=" + scores);

        System.out.println("computeIfAbsent Linus="
                + scores.computeIfAbsent("Linus", name -> name.length()));
        System.out.println("computeIfAbsent skipped="
                + scores.computeIfAbsent("Skipped", name -> null));
        System.out.println("computeIfPresent Grace="
                + scores.computeIfPresent("Grace", (name, score) -> score + 2));
        System.out.println("compute Ada="
                + scores.compute("Ada", (name, score) -> score == null ? 1 : score + 1));
        System.out.println("compute removes Linus="
                + scores.compute("Linus", (name, score) -> null));

        System.out.println("merge Hopper=" + scores.merge("Hopper", 4, Integer::sum));
        System.out.println("merge Grace=" + scores.merge("Grace", 3, Integer::sum));
        System.out.println("merge removes Hopper="
                + scores.merge("Hopper", 1, (oldScore, newScore) -> null));

        System.out.println("entries:");
        for (Map.Entry<String, Integer> entry : scores.entrySet()) {
            System.out.println(entry.getKey() + "=" + entry.getValue());
        }

        Map<String, Integer> nullable = new LinkedHashMap<>();
        nullable.put("NullScore", null);
        System.out.println("mapped null get=" + nullable.get("NullScore")
                + " containsKey=" + nullable.containsKey("NullScore"));
        System.out.println("mapped null getOrDefault="
                + nullable.getOrDefault("NullScore", -1));
	}
    /** Returns the mapped value while preserving both caller-supplied types. */
    static <K, V> V read(Map<K, V> map, K key) { return map.get(key); }
}