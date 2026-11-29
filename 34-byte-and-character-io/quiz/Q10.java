// expect: output
// > EFG
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class Q10 {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".txt");
        try (FileWriter writer = new FileWriter(file.toFile())) {
            writer.write("A");
        }
        try (FileWriter writer = new FileWriter(file.toFile(), true)) {
            writer.write("B");
        }
        try (FileOutputStream output = new FileOutputStream(file.toFile())) {
            output.write(67);
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.APPEND)) {
            writer.write("D");
        }
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            writer.write("E");
            writer.write("F");
        }
        try (FileOutputStream output = new FileOutputStream(file.toFile(), true)) {
            output.write(71);
        }
        System.out.println(Files.readString(file));
        Files.delete(file);
    }
}
