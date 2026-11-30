// expect: output
// > none first none none
public class Q13 {
    static final ThreadLocal<String> SESSION = ThreadLocal.withInitial(() -> "none");

    public static void main(String[] args) throws InterruptedException {
        SESSION.set("main");
        Thread first = Thread.ofVirtual().start(() -> {
            System.out.print(SESSION.get() + " ");
            SESSION.set("first");
            System.out.print(SESSION.get() + " ");
        });
        first.join();
        Thread second = Thread.ofPlatform().start(() -> System.out.print(SESSION.get() + " "));
        second.join();
        SESSION.remove();
        System.out.println(SESSION.get());
    }
}
