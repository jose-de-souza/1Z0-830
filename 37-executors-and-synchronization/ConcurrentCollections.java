import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Uses the collections that several threads may change at once. */
public class ConcurrentCollections {
    public static void main(String[] args) throws Exception {
        Map<String, Integer> packed = new ConcurrentHashMap<>();
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            for (int task = 0; task < 1000; task++) {
                int number = task;
                executor.execute(() -> {
                    packed.merge(number % 2 == 0 ? "KB-21" : "MS-10", 1, Integer::sum);
                    log.add("task " + number);
                    queue.offer(number);
                });
            }
        }
        System.out.println(packed.get("KB-21") + " " + packed.get("MS-10") + " " + log.size() + " " + queue.size());
        try {
            packed.put("CB-7", null);
        } catch (NullPointerException problem) {
            System.out.println("ConcurrentHashMap accepts neither null keys nor null values");
        }

        List<String> steps = new CopyOnWriteArrayList<>(List.of("pick", "pack"));
        int seen = 0;
        for (String step : steps) {
            steps.add(step + " again");
            seen++;
        }
        System.out.println(seen + " " + steps);

        BlockingQueue<String> belt = new ArrayBlockingQueue<>(2);
        System.out.println(belt.offer("A") + " " + belt.offer("B") + " " + belt.offer("C") + " "
                + belt.offer("C", 20, TimeUnit.MILLISECONDS) + " " + belt.remainingCapacity());
        System.out.println(belt.take() + " " + belt.poll() + " " + belt.poll() + " "
                + belt.poll(20, TimeUnit.MILLISECONDS));
        Thread producer = new Thread(() -> {
            try {
                belt.put("from the producer");
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        producer.start();
        System.out.println(belt.take());

        CountDownLatch allDone = new CountDownLatch(3);
        CyclicBarrier together = new CyclicBarrier(3, () -> System.out.println("three workers are at the barrier"));
        try (ExecutorService executor = Executors.newFixedThreadPool(3)) {
            for (int worker = 0; worker < 3; worker++) {
                executor.submit(() -> {
                    together.await();
                    allDone.countDown();
                    return null;
                });
            }
            allDone.await();
        }
        System.out.println(allDone.getCount());
    }
}
