// expect: does not compile
// message: local variables referenced from a lambda expression must be final or effectively final
public class Trap07 {
    public static void main(String[] args) throws InterruptedException {
        int total = 0;
        Thread worker = new Thread(() -> total = 42);
        worker.start();
        worker.join();
        System.out.println(total);
    }
}
