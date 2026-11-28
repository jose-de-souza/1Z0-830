// expect: does not compile
// message: overridden method does not throw IOException
import java.io.IOException;

public class Trap05 {
    static class Exporter {
        void export() {
            System.out.println("exported");
        }
    }

    static class FileExporter extends Exporter {
        @Override
        void export() throws IOException {
            throw new IOException("disk full");
        }
    }

    public static void main(String[] args) {
        Exporter exporter = new FileExporter();
        exporter.export();
    }
}
