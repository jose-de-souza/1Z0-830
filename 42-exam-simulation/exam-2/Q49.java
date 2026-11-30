// objective: Managing Concurrent Code Execution
// key: E
// expect: output
// > [main, worker] NEW TERMINATED refused
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Q49 {
    public static void main(String[] args) throws InterruptedException {
        List<String> log = Collections.synchronizedList(new ArrayList<>());
        Thread thread = new Thread(() -> log.add(Thread.currentThread().getName()), "worker");
        thread.run();
        Thread.State before = thread.getState();
        thread.start();
        thread.join();
        String text = log + " " + before + " " + thread.getState();
        try {
            thread.start();
        } catch (IllegalThreadStateException e) {
            text += " refused";
        }
        System.out.println(text);
    }
}
