import java.util.ArrayDeque;
import java.util.Deque;

/** Uses the front of a deque as a last-in, first-out history. */
public final class FulfillmentHistory {
    private final Deque<String> events = new ArrayDeque<>();

    public void record(String event) {
        events.push(event);
    }

    public String undo() {
        return events.pop();
    }

    public String latest() {
        return events.peek();
    }
}