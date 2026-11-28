import java.io.Closeable;
import java.io.IOException;

/** Shows a resource that cannot be opened, a resource that is null, and a checked close(). */
public class ResourceEdges {
    static class Feed implements Closeable {
        private final String name;

        Feed(String name, boolean available) throws IOException {
            if (!available) {
                throw new IOException("cannot open " + name);
            }
            this.name = name;
            System.out.println("open " + name);
        }

        void read() {
            System.out.println("read " + name);
        }

        @Override
        public void close() throws IOException {
            System.out.println("close " + name);
        }
    }

    public static void main(String[] args) {
        try (Feed prices = new Feed("prices", true); Feed stock = new Feed("stock", false)) {
            prices.read();
            stock.read();
        } catch (IOException problem) {
            System.out.println("caught: " + problem.getMessage());
        }

        try (Feed none = null) {
            System.out.println("the body runs with " + none);
        } catch (IOException problem) {
            System.out.println("not reached");
        }
        System.out.println("no NullPointerException");
    }
}
