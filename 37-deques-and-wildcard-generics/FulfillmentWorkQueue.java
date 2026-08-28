import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/** Schedules ordinary and expedited jobs at opposite deque ends. */
public final class FulfillmentWorkQueue {
    private final Deque<FulfillmentJob> jobs = new ArrayDeque<>();

    public void schedule(FulfillmentJob job) {
        jobs.addLast(job);
    }

    public boolean expedite(FulfillmentJob job) {
        return jobs.offerFirst(job);
    }

    public FulfillmentJob next() {
        return jobs.pollFirst();
    }

    public FulfillmentJob lastScheduled() {
        return jobs.peekLast();
    }

    public List<FulfillmentJob> snapshot() {
        return List.copyOf(jobs);
    }
}