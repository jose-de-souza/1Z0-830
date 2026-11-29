// expect: output
// > 285 302 233 true
// > NEW false false
// > stopped early, flag restored: true | TERMINATED conveyor
// > the conveyor thread cannot be started again
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class ParcelScanner {
    static int weigh(String parcel) {
        int grams = 0;
        for (char letter : parcel.toCharArray()) {
            grams += letter;
        }
        return grams;
    }

    static int[] weighAll(List<String> parcels, boolean virtual) throws InterruptedException {
        int[] weights = new int[parcels.size()];
        List<Thread> workers = new ArrayList<>();
        for (int index = 0; index < parcels.size(); index++) {
            int slot = index;
            Runnable task = () -> weights[slot] = weigh(parcels.get(slot));
            Thread worker = virtual
                    ? Thread.ofVirtual().unstarted(task)
                    : Thread.ofPlatform().name("scanner-" + slot).unstarted(task);
            workers.add(worker);
            worker.start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        return weights;
    }

    public static void main(String[] args) throws InterruptedException {
        List<String> parcels = List.of("KB-21", "MS-10", "CB-7");
        int[] onPlatform = weighAll(parcels, false);
        int[] onVirtual = weighAll(parcels, true);
        System.out.println(onPlatform[0] + " " + onPlatform[1] + " " + onPlatform[2] + " "
                + java.util.Arrays.equals(onPlatform, onVirtual));

        CountDownLatch waiting = new CountDownLatch(1);
        String[] report = new String[1];
        Thread conveyor = Thread.ofPlatform().name("conveyor").unstarted(() -> {
            waiting.countDown();
            try {
                Thread.sleep(60_000);
                report[0] = "ran the full minute";
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                report[0] = "stopped early, flag restored: " + Thread.currentThread().isInterrupted();
            }
        });
        System.out.println(conveyor.getState() + " " + conveyor.isAlive() + " " + conveyor.isDaemon());
        conveyor.start();
        waiting.await();
        conveyor.interrupt();
        conveyor.join();
        System.out.println(report[0] + " | " + conveyor.getState() + " " + conveyor.getName());

        try {
            conveyor.start();
        } catch (IllegalThreadStateException problem) {
            System.out.println("the conveyor thread cannot be started again");
        }
    }
}
