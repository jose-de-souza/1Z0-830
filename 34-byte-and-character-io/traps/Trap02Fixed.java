// expect: output
// > 11
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Trap02Fixed {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".txt");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile()))) {
            writer.write("O-500,READY");
        }
        System.out.println(Files.size(file));
        Files.delete(file);
    }
}
