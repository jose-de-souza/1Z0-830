import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.RecursiveTask;

/** Interrupts a blocked virtual thread and joins it for deterministic output. */
public class ConcurrencyExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<String> jobs = new ArrayBlockingQueue<>(1);
        CountDownLatch ready = new CountDownLatch(1);

        Thread worker = Thread.ofVirtual().start(() -> {
            try {
                ready.countDown();
                jobs.take();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                System.out.println("workerRestoredInterrupt="
                        + Thread.currentThread().isInterrupted());
            }
        });

        ready.await();
        while (worker.getState() != Thread.State.WAITING) {
            Thread.onSpinWait();
        }
        worker.interrupt();
        worker.join();
        System.out.println("workerState=" + worker.getState() + " queueEmpty=" + jobs.isEmpty());

        try (ForkJoinPool pool = new ForkJoinPool(2)) {
            System.out.println("forkJoinSum=" + pool.invoke(new RangeSum(1, 10)));
        }
    }

    static final class RangeSum extends RecursiveTask<Integer> {
        private static final long serialVersionUID = 1L;
        private final int start;
        private final int end;

        RangeSum(int start, int end) {
            this.start = start;
            this.end = end;
        }

        @Override
        protected Integer compute() {
            if (end - start <= 2) {
                int total = 0;
                for (int value = start; value <= end; value++) total += value;
                return total;
            }
            int middle = (start + end) / 2;
            RangeSum left = new RangeSum(start, middle);
            left.fork();
            int right = new RangeSum(middle + 1, end).compute();
            return left.join() + right;
        }
    }
}