// expect: output
// > 6 6 100 200 truefalse anull
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Q10 {
    public static void main(String[] args) throws Exception {
        List<Integer> numbers = new CopyOnWriteArrayList<>(List.of(1, 2, 3));
        int sum = 0;
        for (int number : numbers) {
            numbers.add(number * 10);
            sum += number;
        }
        Map<String, Integer> counts = new ConcurrentHashMap<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            for (int task = 0; task < 300; task++) {
                int number = task;
                executor.execute(() -> counts.merge(number % 3 == 0 ? "three" : "other", 1, Integer::sum));
            }
        }
        BlockingQueue<String> queue = new ArrayBlockingQueue<>(1);
        System.out.println(sum + " " + numbers.size() + " " + counts.get("three") + " " + counts.get("other") + " "
                + queue.offer("a") + queue.offer("b") + " " + queue.poll() + queue.poll());
    }
}
