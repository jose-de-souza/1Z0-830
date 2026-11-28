import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Reads and writes bytes, one at a time and in blocks. */
public class ByteStreams {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".bin");
        try {
            try (OutputStream output = new FileOutputStream(file.toFile())) {
                output.write(65);
                output.write(new byte[] {66, 67, 68, 69});
                output.write(new byte[] {70, 71, 72}, 1, 2);
                output.write(321);
            }
            System.out.println(Files.size(file) + " " + Arrays.toString(Files.readAllBytes(file)));

            try (InputStream input = new FileInputStream(file.toFile())) {
                int first = input.read();
                byte[] block = new byte[4];
                int count = input.read(block);
                int nextCount = input.read(block);
                int atEnd = input.read(block);
                System.out.println(first + " " + (char) first + " " + count + " " + nextCount + " " + atEnd + " "
                        + Arrays.toString(block) + " " + input.read());
            }

            try (OutputStream output = new FileOutputStream(file.toFile(), true)) {
                output.write(90);
            }
            try (InputStream input = Files.newInputStream(file);
                    ByteArrayOutputStream copy = new ByteArrayOutputStream()) {
                long transferred = input.transferTo(copy);
                System.out.println(transferred + " " + copy.size() + " " + copy.toByteArray()[8]);
            }

            InputStream unsigned = new ByteArrayInputStream(new byte[] {-1, 0, 127, -128});
            System.out.println(unsigned.read() + " " + unsigned.read() + " " + unsigned.read() + " "
                    + unsigned.read() + " " + unsigned.read() + " " + unsigned.available());
        } finally {
            Files.delete(file);
        }
    }
}
