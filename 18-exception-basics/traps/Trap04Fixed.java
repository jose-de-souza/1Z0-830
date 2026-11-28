// expect: output
// > saved order
import java.io.IOException;

public class Trap04Fixed {
    static void save(String text) throws IOException {
        if (text.isEmpty()) {
            throw new IOException("nothing to save");
        }
        System.out.println("saved " + text);
    }

    public static void main(String[] args) throws IOException {
        save("order");
    }
}
