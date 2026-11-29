// expect: output
// > interrupted: false
public class Trap04 {
    public static void main(String[] args) throws InterruptedException {
        Thread.currentThread().interrupt();
        if (Thread.interrupted()) {
            System.out.println("interrupted: " + Thread.interrupted());
        }
    }
}
