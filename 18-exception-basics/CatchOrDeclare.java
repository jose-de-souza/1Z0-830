import java.io.FileNotFoundException;
import java.io.IOException;

/** Shows the two ways to satisfy the compiler about a checked exception. */
public class CatchOrDeclare {
    static void load(String name) throws IOException {
        if (name.isBlank()) {
            throw new IOException("no file name");
        }
        System.out.println("loaded " + name);
    }

    static void loadQuietly(String name) {
        try {
            load(name);
        } catch (IOException problem) {
            System.out.println("caught: " + problem.getMessage());
        }
    }

    static void loadAll() throws IOException {
        load("orders");
        load(" ");
        load("customers");
    }

    static void check(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("negative quantity");
        }
    }

    static class Reader {
        void read() throws IOException {
            System.out.println("Reader.read");
        }
    }

    static class FileReader extends Reader {
        @Override
        void read() throws FileNotFoundException {
            System.out.println("FileReader.read");
        }
    }

    static class MemoryReader extends Reader {
        @Override
        void read() {
            System.out.println("MemoryReader.read");
        }
    }

    public static void main(String[] args) {
        loadQuietly("products");
        loadQuietly("");

        try {
            loadAll();
        } catch (IOException problem) {
            System.out.println("loadAll stopped: " + problem.getMessage());
        }

        try {
            check(-1);
        } catch (IllegalArgumentException problem) {
            System.out.println("unchecked: " + problem.getMessage());
        }

        MemoryReader memory = new MemoryReader();
        memory.read();

        Reader reader = new FileReader();
        try {
            reader.read();
        } catch (IOException problem) {
            System.out.println("not reached");
        }
    }
}
