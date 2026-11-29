/** Creates platform threads in the three usual ways, and shows what start() does that run() does not. */
public class CreatingThreads {
    static class LabelPrinter extends Thread {
        LabelPrinter() {
            super("label-printer");
        }

        @Override
        public void run() {
            System.out.println("subclass runs on " + Thread.currentThread().getName());
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.println("task runs on " + Thread.currentThread().getName());

        Thread first = new Thread(task, "packer-1");
        first.start();
        first.join();

        Thread second = Thread.ofPlatform().name("packer-2").start(task);
        second.join();

        Thread third = Thread.ofPlatform().name("packer-3").unstarted(task);
        System.out.println("packer-3 is alive before start: " + third.isAlive());
        third.start();
        third.join();

        Thread subclass = new LabelPrinter();
        subclass.start();
        subclass.join();

        Thread notStarted = new Thread(task, "packer-4");
        notStarted.run();
        task.run();
        System.out.println(notStarted.isAlive() + " " + notStarted.getState() + " "
                + Thread.currentThread().getName() + " " + first.isAlive());
    }
}
