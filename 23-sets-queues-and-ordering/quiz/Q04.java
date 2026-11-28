// expect: output
// > T3 T2 T4 T1
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Q04 {
    record Task(String id, int priority, String zone) {
    }

    public static void main(String[] args) {
        List<Task> tasks = new ArrayList<>(List.of(new Task("T1", 2, "B"), new Task("T2", 5, null),
                new Task("T3", 5, "A"), new Task("T4", 2, "A")));
        tasks.sort(Comparator.comparingInt(Task::priority).reversed()
                .thenComparing(Task::zone, Comparator.nullsLast(Comparator.naturalOrder())));
        StringBuilder order = new StringBuilder();
        for (Task task : tasks) {
            order.append(task.id()).append(' ');
        }
        System.out.println(order.toString().strip());
    }
}
