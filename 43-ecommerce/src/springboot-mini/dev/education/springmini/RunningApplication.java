package dev.education.springmini;

import com.sun.net.httpserver.HttpServer;
import java.util.concurrent.ExecutorService;

public final class RunningApplication implements AutoCloseable {
    private final HttpServer server;
    private final ExecutorService executor;

    RunningApplication(HttpServer server, ExecutorService executor) {
        this.server = server;
        this.executor = executor;
    }

    /** The port the server listens on; useful when the application was started on port 0. */
    public int port() {
        return server.getAddress().getPort();
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }
}