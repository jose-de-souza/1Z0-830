package dev.education.springmini;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Answers every request under /api: finds the route, calls the controller method, and turns
 * an exception into an answer with the help of the @ExceptionHandler methods.
 */
final class Router implements HttpHandler {
    private final List<Route> routes = new ArrayList<>();
    private final List<AdviceMethod> advice;

    Router(List<Object> controllers, List<Object> adviceBeans) {
        advice = adviceBeans.stream()
                .flatMap(bean -> Arrays.stream(bean.getClass().getDeclaredMethods())
                        .filter(method -> method.isAnnotationPresent(ExceptionHandler.class))
                        .map(method -> new AdviceMethod(bean, method)))
                .toList();
        controllers.forEach(this::register);
    }

    /** Reads the mapping annotations of a controller once, at the start. */
    private void register(Object controller) {
        RequestMapping base = controller.getClass().getAnnotation(RequestMapping.class);
        String prefix = base == null ? "" : base.value();
        for (Method method : controller.getClass().getDeclaredMethods()) {
            GetMapping get = method.getAnnotation(GetMapping.class);
            PostMapping post = method.getAnnotation(PostMapping.class);
            PutMapping put = method.getAnnotation(PutMapping.class);
            PatchMapping patch = method.getAnnotation(PatchMapping.class);
            DeleteMapping delete = method.getAnnotation(DeleteMapping.class);
            RequestMapping mapping = method.getAnnotation(RequestMapping.class);
            if (get != null) {
                add("GET", prefix + get.value(), controller, method);
            }
            if (post != null) {
                add("POST", prefix + post.value(), controller, method);
            }
            if (put != null) {
                add("PUT", prefix + put.value(), controller, method);
            }
            if (patch != null) {
                add("PATCH", prefix + patch.value(), controller, method);
            }
            if (delete != null) {
                add("DELETE", prefix + delete.value(), controller, method);
            }
            if (mapping != null) {
                for (RequestMethod requestMethod : mapping.method()) {
                    add(requestMethod.name(), prefix + mapping.value(), controller, method);
                }
            }
        }
    }

    private void add(String verb, String template, Object controller, Method method) {
        if (routes.stream().anyMatch(route -> route.verb().equals(verb) && route.template().equals(template))) {
            throw new IllegalArgumentException("Duplicate route: " + verb + " " + template);
        }
        routes.add(Route.of(verb, template, controller, method));
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HttpResponse response;
        try {
            response = answer(exchange);
        } catch (RuntimeException exception) {
            response = handleException(exception);
        }
        send(exchange, response);
    }

    private HttpResponse answer(HttpExchange exchange) {
        for (Route route : routes) {
            Map<String, String> variables = route.match(exchange.getRequestMethod(), exchange.getRequestURI().getPath());
            if (variables != null) {
                return route.invoke(exchange, variables);
            }
        }
        return HttpResponse.json(404, "{\"error\":\"Route not found\"}");
    }

    /** The first handler that names the exception's type decides; a stack trace never leaves the server. */
    private HttpResponse handleException(RuntimeException exception) {
        for (AdviceMethod handler : advice) {
            if (handler.supports(exception)) {
                return handler.invoke(exception);
            }
        }
        if (exception instanceof IllegalArgumentException) {
            return HttpResponse.json(400, jsonError(exception.getMessage()));
        }
        exception.printStackTrace();
        return HttpResponse.json(500, "{\"error\":\"Internal server error\"}");
    }

    static void send(HttpExchange exchange, HttpResponse response) throws IOException {
        byte[] bytes = response.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", response.contentType());
        // 204 No Content has no body; -1 tells the server so.
        exchange.sendResponseHeaders(response.status(), response.status() == 204 ? -1 : bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            if (response.status() != 204) {
                output.write(bytes);
            }
        }
    }

    private static String jsonError(String message) {
        String safe = message == null ? "Invalid request" : message.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"error\":\"" + safe + "\"}";
    }

    /** A method annotated with @ExceptionHandler, and the bean it belongs to. */
    private record AdviceMethod(Object bean, Method method) {
        boolean supports(Throwable failure) {
            return Arrays.stream(method.getAnnotation(ExceptionHandler.class).value())
                    .anyMatch(type -> type.isInstance(failure));
        }

        HttpResponse invoke(RuntimeException failure) {
            try {
                return (HttpResponse) method.invoke(bean, failure);
            } catch (IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException("Exception handler failed: " + method, exception);
            }
        }
    }
}
