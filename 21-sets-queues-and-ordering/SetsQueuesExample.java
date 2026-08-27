import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import java.util.Queue;
import java.util.TreeSet;
/** Contrasts sorted uniqueness with first-in-first-out queue processing. */
public class SetsQueuesExample {
    private record Candidate(String name, Integer score, String nickname)
            implements Comparable<Candidate> {
        @Override
        public int compareTo(Candidate other) {
            return name.compareTo(other.name);
        }
    }

    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
	public static void main(String[] args) {
		var unique = new TreeSet<String>();
		unique.add("B"); unique.add("A"); // Set order is natural, not insertion order.
		Queue<String> queue = new ArrayDeque<>();
		queue.add("first"); queue.add("second");
		System.out.println(unique + " " + queue.remove()); // remove consumes the queue head.

        List<Candidate> candidates = List.of(
                new Candidate("Rita", 90, null),
                new Candidate("Mia", 90, "m"),
                new Candidate("Omar", 75, null));
        Comparator<Candidate> ranking = Comparator
                .comparing(Candidate::score, Comparator.nullsLast(Integer::compareTo))
                .reversed()
                .thenComparing(Candidate::nickname, Comparator.nullsFirst(String::compareTo))
                .thenComparing(Candidate::name);
        System.out.println("natural=" + candidates.stream().sorted().map(Candidate::name).toList());
        System.out.println("ranking=" + candidates.stream().sorted(ranking)
                .map(Candidate::name).toList());
	}
}