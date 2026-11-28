import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads and writes characters, and shows that characters and bytes are not the same count. */
public class CharacterStreams {
    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".txt");
        try {
            String text = "café 3€";
            System.out.println(text.length() + " " + text.getBytes(StandardCharsets.UTF_8).length + " "
                    + text.getBytes(StandardCharsets.ISO_8859_1).length + " "
                    + text.getBytes(StandardCharsets.UTF_16).length);

            try (Writer writer = new FileWriter(file.toFile(), StandardCharsets.UTF_8)) {
                writer.write(text);
                writer.write('!');
                writer.write("abcdef", 1, 2);
            }
            System.out.println(Files.size(file));

            try (Reader reader = new FileReader(file.toFile(), StandardCharsets.UTF_8)) {
                int first = reader.read();
                char[] block = new char[5];
                int count = reader.read(block);
                System.out.println((char) first + " " + first + " " + count + " " + (int) block[2] + " "
                        + (block[2] == 'é'));
            }

            try (Reader wrong = new InputStreamReader(new FileInputStream(file.toFile()),
                    StandardCharsets.ISO_8859_1)) {
                char[] all = new char[100];
                System.out.println(wrong.read(all) + " characters when the bytes are read with the wrong charset");
            }

            try (Writer bridge = new OutputStreamWriter(new FileOutputStream(file.toFile()),
                    StandardCharsets.UTF_16)) {
                bridge.write("ab");
            }
            System.out.println(Files.size(file));
        } finally {
            Files.delete(file);
        }
    }
}
