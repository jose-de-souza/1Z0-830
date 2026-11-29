// expect: output
// > true
// > true
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Trap09Fixed {
    public static void main(String[] args) throws IOException {
        Path folder = Files.createTempDirectory("unit33-");
        System.out.println(Files.exists(folder));
        System.out.println(Files.size(folder) >= 0);
        Files.delete(folder);
    }
}
