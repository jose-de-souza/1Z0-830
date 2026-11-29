// expect: output
// > 42
public class Trap07Fixed {
    public static void main(String[] args) throws InterruptedException {
        int[] total = new int[1];
        Thread worker = new Thread(() -> total[0] = 42);
        worker.start();
        worker.join();
        System.out.println(total[0]);
    }
}
