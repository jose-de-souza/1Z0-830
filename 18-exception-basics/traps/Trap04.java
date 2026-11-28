// expect: does not compile
// message: unreported exception IOException; must be caught or declared to be thrown
import java.io.IOException;

public class Trap04 {
    static void save(String text) throws IOException {
        if (text.isEmpty()) {
            throw new IOException("nothing to save");
        }
        System.out.println("saved " + text);
    }

    public static void main(String[] args) {
        save("order");
    }
}
