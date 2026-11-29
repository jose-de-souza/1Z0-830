// expect: output
// > packing
// > packing
public class Trap02Fixed {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> System.out.println("packing");
        Thread worker = new Thread(task);
        worker.start();
        worker.join();
        Thread second = new Thread(task);
        second.start();
        second.join();
    }
}
