import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;

/** Runs set and queue ordering decisions for dispatch work. */
public final class DispatchOrderingApplication {
    private DispatchOrderingApplication() {
    }

    public static void main(String[] args) {
        var standard = new DispatchTask("O-100", 2, "B");
        var nullZone = new DispatchTask("O-101", 5, null);
        var priority = new DispatchTask("O-102", 5, "A");

        var uniqueOrders = new LinkedHashSet<>(List.of(standard, nullZone, priority, standard));
        System.out.println("Unique/insertion: " + uniqueOrders.size() + "/"
                + uniqueOrders.stream().map(DispatchTask::orderId).toList());

        var natural = new TreeSet<>(uniqueOrders);
        System.out.println("Natural IDs: "
                + natural.stream().map(DispatchTask::orderId).toList());

        var ranked = new TreeSet<>(DispatchScheduler.DISPATCH_ORDER);
        ranked.addAll(uniqueOrders);
        System.out.println("Dispatch ranking: "
                + ranked.stream().map(DispatchTask::orderId).toList());

        var priorityOnly = new TreeSet<>(Comparator.comparingInt(DispatchTask::priority));
        priorityOnly.addAll(uniqueOrders);
        System.out.println("Priority-only distinct: " + priorityOnly.size());

        var scheduler = new DispatchScheduler();
        scheduler.schedule(standard);
        scheduler.schedule(nullZone);
        scheduler.schedule(priority);
        System.out.println("FIFO next: " + scheduler.nextArrival().orderId());
        System.out.println("Priority order: " + scheduler.priorityOrder());
        System.out.println("Priority next: " + scheduler.nextPriority().orderId());

        var empty = new java.util.ArrayDeque<String>();
        System.out.println("Empty peek/poll: " + empty.peek() + "/" + empty.poll());
        try {
            empty.remove();
        } catch (java.util.NoSuchElementException exception) {
            System.out.println("Empty remove rejected");
        }
    }
}