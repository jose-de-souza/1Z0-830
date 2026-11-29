// expect: throws java.lang.IllegalThreadStateException
// > packing
public class Trap02 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> System.out.println("packing"));
        worker.start();
        worker.join();
        worker.start();
    }
}
