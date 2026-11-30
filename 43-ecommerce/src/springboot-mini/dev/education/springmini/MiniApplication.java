package dev.education.springmini;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The entry point of the library. Starting an application is three steps, each in a class of
 * its own: BeanFactory creates the objects and connects them, Router maps requests under /api
 * to controller methods, and StaticFiles serves everything else from a folder.
 */
public final class MiniApplication {
    private MiniApplication() {
    }

    /** Creates one object of each bean type and connects them, without a server. */
    public static ApplicationContext context(Class<?>... beanTypes) {
        return new ApplicationContext(new BeanFactory(List.of(beanTypes)));
    }

    /**
     * Creates one object of each bean type and of the application class, and starts an HTTP
     * server for them. Port 0 lets the system choose a free port.
     */
    public static RunningApplication run(Class<?> applicationClass, int port, Path staticRoot, Class<?>... beanTypes) {
        if (!applicationClass.isAnnotationPresent(SpringBootApplication.class)) {
            throw new IllegalArgumentException(applicationClass.getName() + " needs @SpringBootApplication");
        }
        List<Class<?>> definitions = new ArrayList<>(List.of(beanTypes));
        if (!definitions.contains(applicationClass)) {
            definitions.add(applicationClass);
        }
        BeanFactory beans = new BeanFactory(definitions);
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
            // One virtual thread for each request: a request that waits for the database
            // holds no platform thread while it waits.
            ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
            server.setExecutor(executor);
            server.createContext("/api", new Router(beans.controllers(), beans.advice()));
            server.createContext("/", new StaticFiles(staticRoot));
            server.start();
            return new RunningApplication(server, executor);
        } catch (IOException exception) {
            throw new IllegalStateException("Cannot start HTTP server on port " + port, exception);
        }
    }
}
