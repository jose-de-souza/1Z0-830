package shop.app;

public class Task implements Runnable {
    public Task() {
    }

    @Override
    public void run() {
        System.out.println("task");
    }
}
