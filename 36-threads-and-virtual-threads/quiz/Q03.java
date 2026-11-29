// expect: throws java.lang.IllegalThreadStateException
// > run
// > TERMINATED
public class Q03 {
    public static void main(String[] args) throws InterruptedException {
        Thread worker = new Thread(() -> System.out.println("run"));
        worker.start();
        worker.join();
        System.out.println(worker.getState());
        worker.start();
        System.out.println("end");
    }
}
