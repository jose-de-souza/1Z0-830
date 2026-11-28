// expect: does not compile
// message: non-static variable this cannot be referenced from a static context
public class Trap08 {
    void report() {
        System.out.println("report");
    }

    public static void main(String[] args) {
        Runnable task = this::report;
        task.run();
    }
}
