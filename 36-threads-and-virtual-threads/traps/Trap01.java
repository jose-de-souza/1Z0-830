// expect: output
// > runs on main
public class Trap01 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> System.out.println("runs on " + Thread.currentThread().getName()), "packer");
        worker.run();
    }
}
