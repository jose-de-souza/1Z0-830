import java.util.LinkedHashMap;
import java.util.Map;

/** Combines a new value with the one that is already stored. */
public class MergeMethod {
    public static void main(String[] args) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        System.out.println(stock.merge("KB-21", 5, (old, added) -> old + added) + " "
                + stock.merge("KB-21", 5, (old, added) -> old + added) + " "
                + stock.merge("KB-21", 2, Integer::sum) + " " + stock);

        System.out.println(stock.merge("KB-21", 0, (old, added) -> null) + " " + stock);

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String word : "to be or not to be".split(" ")) {
            counts.merge(word, 1, Integer::sum);
        }
        System.out.println(counts);

        Map<String, String> notes = new LinkedHashMap<>();
        notes.put("KB-21", null);
        System.out.println(notes.merge("KB-21", "fragile", (old, added) -> old + ", " + added) + " "
                + notes.merge("KB-21", "heavy", (old, added) -> old + ", " + added));
    }
}
