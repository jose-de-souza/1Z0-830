import java.util.List;

/** Observable result of manually splitting and traversing one source. */
public record SplitInspection(
        long originalEstimate,
        long splitEstimate,
        long remainderEstimate,
        boolean ordered,
        List<String> traversal) {
    public SplitInspection {
        traversal = List.copyOf(traversal);
    }
}