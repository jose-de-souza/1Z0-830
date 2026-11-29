// expect: does not compile
// message: unreported exception InterruptedException; must be caught or declared to be thrown
public class Trap09 {
    public static void main(String[] args) throws InterruptedException {
        Runnable pause = () -> Thread.sleep(10);
        Thread worker = new Thread(pause);
        worker.start();
        worker.join();
        System.out.println("done");
    }
}
