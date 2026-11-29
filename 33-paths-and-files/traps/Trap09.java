// expect: does not compile
// message: unreported exception IOException; must be caught or declared to be thrown
import java.nio.file.Files;
import java.nio.file.Path;

public class Trap09 {
    public static void main(String[] args) {
        System.out.println(Files.exists(Path.of("Trap09.java")));
        System.out.println(Files.size(Path.of("Trap09.java")) > 0);
    }
}
