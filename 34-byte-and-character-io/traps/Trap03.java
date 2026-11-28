// expect: output
// > second;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Trap03 {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".log");
        try (FileWriter writer = new FileWriter(file.toFile())) {
            writer.write("first;");
        }
        try (FileWriter writer = new FileWriter(file.toFile())) {
            writer.write("second;");
        }
        System.out.println(Files.readString(file));
        Files.delete(file);
    }
}
