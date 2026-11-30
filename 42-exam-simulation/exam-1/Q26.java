// objective: Handling Exceptions
// key: A
// expect: does not compile
// message: overridden method does not throw StockException
import java.io.IOException;

public class Q26 {
    static class StockException extends Exception {
        StockException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static class Store {
        void load() throws IOException {
            throw new IOException("disk");
        }
    }

    static class Cache extends Store {
        @Override
        void load() throws StockException {
            try {
                super.load();
            } catch (IOException e) {
                throw new StockException("cache", e);
            }
        }
    }

    public static void main(String[] args) throws Exception {
        new Cache().load();
    }
}
