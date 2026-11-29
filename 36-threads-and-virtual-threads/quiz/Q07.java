// expect: does not compile
// message: Thread.sleep(10);
// message: thread.join();
// message: Runnable first = () -> Thread.sleep(10);
// message: 3 errors
import java.util.concurrent.Callable;

public class Q07 {
    static class Packer extends Thread {
        @Override
        public void run() {
            Thread.sleep(10);
        }
    }

    static void waitFor(Thread thread) {
        thread.join();
    }

    public static void main(String[] args) throws InterruptedException {
        Runnable first = () -> Thread.sleep(10);
        Callable<Integer> second = () -> {
            Thread.sleep(10);
            return 1;
        };
        Thread.sleep(10);
        System.out.println(first + " " + second);
    }
}
