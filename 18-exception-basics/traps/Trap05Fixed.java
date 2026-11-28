// expect: output
// > disk full
import java.io.IOException;
import java.io.UncheckedIOException;

public class Trap05Fixed {
    static class Exporter {
        void export() {
            System.out.println("exported");
        }
    }

    static class FileExporter extends Exporter {
        @Override
        void export() {
            throw new UncheckedIOException(new IOException("disk full"));
        }
    }

    public static void main(String[] args) {
        Exporter exporter = new FileExporter();
        try {
            exporter.export();
        } catch (UncheckedIOException problem) {
            System.out.println(problem.getCause().getMessage());
        }
    }
}
