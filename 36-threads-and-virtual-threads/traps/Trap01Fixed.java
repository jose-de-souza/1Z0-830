// expect: output
// > runs on packer
public class Trap01Fixed {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> System.out.println("runs on " + Thread.currentThread().getName()), "packer");
        worker.start();
        worker.join();
    }
}
