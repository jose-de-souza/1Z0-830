import java.util.ArrayList;
import java.util.List;

/** Shows what the starting thread and the started thread may rely on. */
public class HappensBefore {
    static int configured;
    static int result;

    public static void main(String[] args) throws InterruptedException {
        configured = 21;
        Thread worker = new Thread(() -> result = configured * 2);
        worker.start();
        worker.join();
        System.out.println("after join: " + result);

        int[] totals = new int[4];
        List<Thread> workers = new ArrayList<>();
        for (int index = 0; index < totals.length; index++) {
            int slot = index;
            Thread thread = new Thread(() -> {
                for (int step = 1; step <= 1000; step++) {
                    totals[slot] += step;
                }
            });
            workers.add(thread);
            thread.start();
        }
        for (Thread thread : workers) {
            thread.join();
        }
        int sum = 0;
        for (int total : totals) {
            sum += total;
        }
        System.out.println("four workers, each with its own slot: " + sum);

        Thread quick = new Thread(() -> { });
        quick.start();
        quick.join();
        quick.join();
        quick.join(100);
        System.out.println("joining a finished thread returns at once: " + quick.isAlive());
    }
}
