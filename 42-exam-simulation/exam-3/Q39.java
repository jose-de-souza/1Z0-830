// objective: Managing Concurrent Code Execution
// key: D
// expect: output
// > true true false NEW TERMINATED true v1
public class Q39 {
    public static void main(String[] args) throws InterruptedException {
        Thread virtual = Thread.ofVirtual().name("v1").unstarted(() -> { });
        Thread platform = Thread.ofPlatform().unstarted(() -> { });
        String text = virtual.isVirtual() + " " + virtual.isDaemon() + " " + platform.isDaemon() + " " + virtual.getState();
        virtual.start();
        virtual.join();
        Thread quick = Thread.startVirtualThread(() -> { });
        quick.join();
        System.out.println(text + " " + virtual.getState() + " " + quick.getName().isEmpty() + " " + virtual.getName());
    }
}
