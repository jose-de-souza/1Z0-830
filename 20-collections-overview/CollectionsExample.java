import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.SequencedCollection;
import java.util.SequencedMap;
import java.util.SequencedSet;
import java.util.TreeSet;

/** Transforms list data into sorted-set and map views before rendering selected values. */
public class CollectionsExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        // Immutable source values are copied into a list that can be changed.
        List<String> names = new ArrayList<>(List.of("Ada", "Lin"));
        names.add("Sam");
        // TreeSet consumes the list and stores the same names in natural sorted order.
        var sorted = new TreeSet<>(names);
        Map<String, Integer> lengths = Map.of("Ada", 3, "Lin", 3);
        // One ordered collection and one map lookup supply the final output values.
        System.out.println(sorted + " " + lengths.get("Ada"));

        SequencedCollection<String> topics = new ArrayList<>(List.of("lists", "sets"));
        topics.addFirst("arrays");
        topics.addLast("maps");
        SequencedCollection<String> reversedTopics = topics.reversed();
        reversedTopics.addFirst("queues");
        System.out.println("sequenced first=" + topics.getFirst() + " last=" + topics.getLast()
            + " reversed=" + reversedTopics);

        SequencedSet<String> stages = new LinkedHashSet<>(List.of("read", "transform", "write"));
        SequencedMap<Integer, String> steps = new LinkedHashMap<>();
        steps.put(1, "read");
        steps.put(2, "write");
        System.out.println("set endpoints=" + stages.getFirst() + "/" + stages.getLast()
            + " map endpoints=" + steps.firstEntry() + "/" + steps.lastEntry());
    }
}