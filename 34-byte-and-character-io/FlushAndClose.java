import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Shows when buffered text reaches the file. */
public class FlushAndClose {
    static class Trace extends FileWriter {
        Trace(Path file) throws IOException {
            super(file.toFile());
        }

        @Override
        public void close() throws IOException {
            System.out.println("the inner writer is closed");
            super.close();
        }
    }

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("unit34-", ".txt");
        try {
            BufferedWriter writer = new BufferedWriter(new Trace(file));
            writer.write("O-500,READY");
            System.out.println("after write: " + Files.size(file));
            writer.flush();
            System.out.println("after flush: " + Files.size(file));
            writer.write(",PACKED");
            System.out.println("after a second write: " + Files.size(file));
            writer.close();
            System.out.println("after close: " + Files.size(file));
            try {
                writer.write("late");
            } catch (IOException problem) {
                System.out.println("write after close: " + problem.getMessage());
            }
            writer.close();
        } finally {
            Files.delete(file);
        }
    }
}
