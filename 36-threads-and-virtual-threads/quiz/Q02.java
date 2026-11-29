// expect: output
// > NEW/false TERMINATED/false RUNNABLE true
public class Q02 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> { });
        String before = worker.getState() + "/" + worker.isAlive();
        worker.start();
        worker.join();
        String after = worker.getState() + "/" + worker.isAlive();
        System.out.println(before + " " + after + " " + Thread.currentThread().getState() + " "
                + Thread.currentThread().isAlive());
    }
}
