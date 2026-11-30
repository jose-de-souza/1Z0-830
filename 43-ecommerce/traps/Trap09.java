// expect: output
// > pen on connection 1
// > ink on null
public class Trap09 {
    /** Stands for the connection that a transaction keeps for its thread. */
    static final ThreadLocal<String> CONNECTION = new ThreadLocal<>();

    static String save(String item) {
        return item + " on " + CONNECTION.get();
    }

    public static void main(String[] args) throws InterruptedException {
        CONNECTION.set("connection 1");
        try {
            System.out.println(save("pen"));
            Thread helper = Thread.ofVirtual().start(() -> System.out.println(save("ink")));
            helper.join();
        } finally {
            CONNECTION.remove();
        }
    }
}
