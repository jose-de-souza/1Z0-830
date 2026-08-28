import java.io.IOException;

/** Represents a closeable destination for exported order data. */
public final class OrderExportWriter implements AutoCloseable {
    private final String name;
    private final boolean failOnClose;

    public OrderExportWriter(String name, boolean failOnClose) {
        this.name = name;
        this.failOnClose = failOnClose;
        System.out.println("open writer: " + name);
    }

    public void write(String orderId) {
        System.out.println("write order: " + orderId);
    }

    public void write(String orderId, ExportSession session) throws IOException {
        session.requireOpen();
        write(orderId);
    }

    @Override
    public void close() throws IOException {
        System.out.println("close writer: " + name);
        if (failOnClose) {
            throw new IOException("writer close failed: " + name);
        }
    }
}