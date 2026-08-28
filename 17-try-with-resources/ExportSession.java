import java.io.IOException;

/** Represents a closeable connection used during order export. */
public final class ExportSession implements AutoCloseable {
    private final String name;
    private final boolean failOnClose;
    private boolean closed;

    public ExportSession(String name, boolean failOnClose) {
        this.name = name;
        this.failOnClose = failOnClose;
        System.out.println("open session: " + name);
    }

    public void requireOpen() throws IOException {
        if (closed) {
            throw new IOException("session is closed: " + name);
        }
    }

    @Override
    public void close() throws IOException {
        System.out.println("close session: " + name);
        closed = true;
        if (failOnClose) {
            throw new IOException("session close failed: " + name);
        }
    }
}