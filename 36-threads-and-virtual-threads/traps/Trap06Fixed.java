// expect: output
// > true
public class Trap06Fixed {
    public static void main(String[] args) throws InterruptedException {
        Thread cleaner = new Thread(() -> { });
        cleaner.setDaemon(true);
        cleaner.start();
        cleaner.join();
        System.out.println(cleaner.isDaemon());
    }
}
