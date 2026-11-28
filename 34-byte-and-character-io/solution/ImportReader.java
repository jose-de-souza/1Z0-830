// expect: output
// > 3 13 [] [fragile, this side up] 10
// > 60 59 60 4
// > [O-500   2, O-501  10, O-502   1, TOTAL  13]
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class ImportReader {
    record Row(String orderId, int quantity, String note) {
    }

    static void writeRows(Path file, List<String> lines) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file.toFile(), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        }
    }

    static List<Row> readRows(Path file) throws IOException {
        List<Row> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file.toFile(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                Scanner scanner = new Scanner(line);
                String orderId = scanner.next();
                int quantity = scanner.nextInt();
                String note = scanner.hasNextLine() ? scanner.nextLine().strip() : "";
                rows.add(new Row(orderId, quantity, note));
            }
        }
        return rows;
    }

    static byte[] copyBytes(Path file) throws IOException {
        try (InputStream input = new FileInputStream(file.toFile());
                ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return output.toByteArray();
        }
    }

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("import-", ".txt");
        try {
            writeRows(file, List.of("O-500 2 café table", "", "O-501 10", "O-502 1 fragile, this side up"));
            List<Row> rows = readRows(file);
            int total = 0;
            for (Row row : rows) {
                total += row.quantity();
            }
            System.out.println(rows.size() + " " + total + " [" + rows.get(1).note() + "] ["
                    + rows.get(2).note() + "] " + rows.get(0).note().length());

            byte[] bytes = copyBytes(file);
            String text = new String(bytes, StandardCharsets.UTF_8);
            System.out.println(bytes.length + " " + text.length() + " " + Files.size(file) + " "
                    + text.lines().count());

            StringWriter report = new StringWriter();
            try (PrintWriter writer = new PrintWriter(report)) {
                for (Row row : rows) {
                    writer.printf(Locale.US, "%-6s%3d%n", row.orderId(), row.quantity());
                }
                writer.printf(Locale.US, "TOTAL %3d", total);
            }
            System.out.println(report.toString().lines().toList());
        } finally {
            Files.delete(file);
        }
    }
}
