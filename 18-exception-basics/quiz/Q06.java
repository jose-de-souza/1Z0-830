// expect: does not compile
// message: void open() throws Exception {
// message: void close() throws IOException {
// message: 2 errors
import java.io.FileNotFoundException;
import java.io.IOException;

public class Q06 {
    static class Source {
        void open() throws IOException {
        }

        void close() {
        }
    }

    static class First extends Source {
        @Override
        void open() {
        }
    }

    static class Second extends Source {
        @Override
        void open() throws FileNotFoundException {
        }
    }

    static class Third extends Source {
        @Override
        void open() throws Exception {
        }
    }

    static class Fourth extends Source {
        @Override
        void close() throws IllegalStateException {
        }
    }

    static class Fifth extends Source {
        @Override
        void close() throws IOException {
        }
    }

    public static void main(String[] args) {
        System.out.println("compiled");
    }
}
