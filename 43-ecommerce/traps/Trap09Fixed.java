// expect: output
// > pen on connection 1
// > ink on connection 1
import java.util.List;

public class Trap09Fixed {
    /** Stands for the connection that a transaction keeps for its thread. */
    static final ThreadLocal<String> CONNECTION = new ThreadLocal<>();

    static String save(String item) {
        return item + " on " + CONNECTION.get();
    }

    public static void main(String[] args) throws InterruptedException {
        CONNECTION.set("connection 1");
        try {
            System.out.println(save("pen"));
            for (String item : List.of("ink")) {
                System.out.println(save(item));
            }
        } finally {
            CONNECTION.remove();
        }
    }
}
