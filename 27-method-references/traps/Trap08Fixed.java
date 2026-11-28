// expect: output
// > report
public class Trap08Fixed {
    void report() {
        System.out.println("report");
    }

    public static void main(String[] args) {
        Runnable task = new Trap08Fixed()::report;
        task.run();
    }
}
