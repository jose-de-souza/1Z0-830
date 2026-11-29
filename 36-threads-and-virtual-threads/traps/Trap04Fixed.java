// expect: output
// > interrupted: true
public class Trap04Fixed {
    public static void main(String[] args) throws InterruptedException {
        Thread.currentThread().interrupt();
        if (Thread.currentThread().isInterrupted()) {
            System.out.println("interrupted: " + Thread.currentThread().isInterrupted());
        }
    }
}
