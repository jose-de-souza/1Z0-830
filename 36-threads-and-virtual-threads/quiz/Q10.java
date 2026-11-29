// expect: output
// > runnable override before runnable
public class Q10 {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.print("runnable ");
        Thread plain = new Thread(task);
        Thread overriding = new Thread(task) {
            @Override
            public void run() {
                System.out.print("override ");
            }
        };
        Thread calling = new Thread(task) {
            @Override
            public void run() {
                System.out.print("before ");
                super.run();
            }
        };
        for (Thread thread : new Thread[] {plain, overriding, calling}) {
            thread.start();
            thread.join();
        }
        System.out.println();
    }
}
