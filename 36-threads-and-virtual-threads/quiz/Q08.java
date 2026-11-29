// expect: output
// > false false true true true NEW TERMINATED
public class Q08 {
    public static void main(String[] args) throws InterruptedException {
        Thread platform = new Thread(() -> { });
        Thread virtual = Thread.ofVirtual().unstarted(() -> { });
        Thread started = Thread.startVirtualThread(() -> { });
        started.join();
        System.out.println(platform.isVirtual() + " " + platform.isDaemon() + " " + virtual.isVirtual() + " "
                + virtual.isDaemon() + " " + virtual.getName().isEmpty() + " " + virtual.getState() + " "
                + started.getState());
    }
}
