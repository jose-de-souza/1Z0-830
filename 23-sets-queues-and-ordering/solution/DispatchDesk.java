// expect: output
// > [O-1, O-2, O-3, O-4] O-1 O-3
// > [O-4, O-1, O-2, O-3]
// > 2 [O-3, O-1]
// > O-3 O-4 4 4
// > [O-3, O-3, O-2, O-1] O-3 O-1
// > null null
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeSet;

public class DispatchDesk {
    record Task(String orderId, int priority, String zone) implements Comparable<Task> {
        @Override
        public int compareTo(Task other) {
            return orderId.compareTo(other.orderId);
        }
    }

    static final Comparator<Task> URGENT_FIRST = Comparator.comparingInt(Task::priority).reversed()
            .thenComparing(Task::zone, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Comparator.naturalOrder());

    static String ids(Iterable<Task> tasks) {
        List<String> ids = new ArrayList<>();
        for (Task task : tasks) {
            ids.add(task.orderId());
        }
        return ids.toString();
    }

    public static void main(String[] args) {
        List<Task> arrivals = List.of(new Task("O-3", 2, "B"), new Task("O-1", 5, null), new Task("O-4", 5, "A"),
                new Task("O-2", 2, "A"), new Task("O-3", 2, "B"));

        TreeSet<Task> byId = new TreeSet<>(arrivals);
        System.out.println(ids(byId) + " " + byId.first().orderId() + " "
                + byId.higher(new Task("O-2", 0, null)).orderId());

        TreeSet<Task> byUrgency = new TreeSet<>(URGENT_FIRST);
        byUrgency.addAll(arrivals);
        System.out.println(ids(byUrgency));

        TreeSet<Task> byPriorityOnly = new TreeSet<>(Comparator.comparingInt(Task::priority));
        byPriorityOnly.addAll(arrivals);
        System.out.println(byPriorityOnly.size() + " " + ids(byPriorityOnly));

        Queue<Task> fifo = new ArrayDeque<>(arrivals);
        Queue<Task> urgent = new PriorityQueue<>(URGENT_FIRST);
        urgent.addAll(arrivals);
        System.out.println(fifo.poll().orderId() + " " + urgent.poll().orderId() + " " + fifo.size() + " "
                + urgent.size());

        Deque<String> undo = new ArrayDeque<>();
        while (!urgent.isEmpty()) {
            undo.push(urgent.poll().orderId());
        }
        System.out.println(undo + " " + undo.pop() + " " + undo.peekLast());
        System.out.println(urgent.peek() + " " + urgent.poll());
    }
}
