// expect: output
// > main B main NEW TERMINATED
public class Q01 {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.print(Thread.currentThread().getName() + " ");
        Thread a = new Thread(task, "A");
        Thread b = new Thread(task, "B");
        a.run();
        b.start();
        b.join();
        task.run();
        System.out.println(a.getState() + " " + b.getState());
    }
}
