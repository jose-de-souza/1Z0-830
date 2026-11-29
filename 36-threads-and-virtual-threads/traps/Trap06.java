// expect: throws java.lang.IllegalThreadStateException
public class Trap06 {
    public static void main(String[] args) throws InterruptedException {
        Thread cleaner = new Thread(() -> { });
        cleaner.start();
        cleaner.setDaemon(true);
        cleaner.join();
        System.out.println(cleaner.isDaemon());
    }
}
