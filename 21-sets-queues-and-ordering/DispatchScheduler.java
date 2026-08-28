import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;

/** Maintains FIFO and priority-based dispatch queues. */
public final class DispatchScheduler {
    public static final Comparator<DispatchTask> DISPATCH_ORDER = Comparator
            .comparingInt(DispatchTask::priority)
            .reversed()
            .thenComparing(DispatchTask::zone,
                    Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(DispatchTask::orderId);

    private final Queue<DispatchTask> arrivalQueue = new ArrayDeque<>();
    private final Queue<DispatchTask> priorityQueue = new PriorityQueue<>(DISPATCH_ORDER);

    public void schedule(DispatchTask task) {
        arrivalQueue.offer(task);
        priorityQueue.offer(task);
    }

    public DispatchTask nextArrival() {
        return arrivalQueue.poll();
    }

    public DispatchTask nextPriority() {
        return priorityQueue.poll();
    }

    public List<String> priorityOrder() {
        var copy = new PriorityQueue<>(priorityQueue);
        var orderIds = new java.util.ArrayList<String>();
        while (!copy.isEmpty()) {
            orderIds.add(copy.remove().orderId());
        }
        return List.copyOf(orderIds);
    }
}