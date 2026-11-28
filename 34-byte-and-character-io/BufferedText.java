import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes text line by line through buffered streams. */
public class BufferedText {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".csv");
        try {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile(), StandardCharsets.UTF_8))) {
                writer.write("O-500,READY");
                writer.newLine();
                writer.write("O-501,HOLD");
                writer.newLine();
                writer.newLine();
                writer.write("O-502,READY");
            }

            List<String> rows = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile(), StandardCharsets.UTF_8))) {
                String row;
                while ((row = reader.readLine()) != null) {
                    rows.add(row);
                }
                System.out.println(rows + " " + rows.size() + " " + rows.get(2).isEmpty() + " " + reader.readLine());
            }

            try (BufferedReader reader = Files.newBufferedReader(file)) {
                System.out.println(reader.lines().filter(row -> row.endsWith("READY")).count());
            }

            try (BufferedWriter writer = Files.newBufferedWriter(file, StandardOpenOption.APPEND)) {
                writer.newLine();
                writer.write("O-503,NEW");
            }
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                System.out.println((char) reader.read() + reader.readLine() + " | " + reader.readLine() + " | "
                        + reader.lines().count());
            }
        } finally {
            Files.delete(file);
        }
    }
}
