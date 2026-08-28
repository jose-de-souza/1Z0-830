package dev.education.springmini;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MiniApplication {
    private MiniApplication() {
    }

    public static RunningApplication run(Class<?> applicationClass, int port, Path staticRoot, Class<?>... beanTypes) {
        if (!applicationClass.isAnnotationPresent(SpringBootApplication.class)) {
            throw new IllegalArgumentException(applicationClass.getName() + " needs @SpringBootApplication");
        }
        try {
            List<Class<?>> definitions = new ArrayList<>(List.of(beanTypes));
            if (!definitions.contains(applicationClass)) definitions.add(applicationClass);
            BeanFactory beans = new BeanFactory(definitions);
            HttpServer server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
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

    private record RouteMatch(Route route, Map<String, String> variables) {
    }

    private record Route(String verb, String template, Pattern pattern, List<String> variableNames,
            Object controller, Method method) {
        RouteMatch match(String requestVerb, String path) {
            if (!verb.equals(requestVerb)) return null;
            Matcher matcher = pattern.matcher(path);
            if (!matcher.matches()) return null;
            Map<String, String> variables = new LinkedHashMap<>();
            for (int index = 0; index < variableNames.size(); index++) {
                variables.put(variableNames.get(index), URLDecoder.decode(matcher.group(index + 1), StandardCharsets.UTF_8));
            }
            return new RouteMatch(this, variables);
        }

        HttpResponse invoke(HttpExchange exchange, Map<String, String> variables) {
            Request request = new Request(exchange);
            request.pathVariables(variables);
            Object[] arguments = Arrays.stream(method.getParameters())
                    .map(parameter -> bind(parameter, request, exchange.getRequestMethod())).toArray();
            try {
                HttpResponse response = (HttpResponse) method.invoke(controller, arguments);
                ResponseStatus status = method.getAnnotation(ResponseStatus.class);
                return status == null ? response : new HttpResponse(status.value(), response.contentType(), response.body());
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Cannot invoke " + method, exception);
            } catch (InvocationTargetException exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof RuntimeException runtimeException) throw runtimeException;
                throw new IllegalStateException("Controller failed: " + method, cause);
            }
        }

        private static Object bind(Parameter parameter, Request request, String verb) {
            if (parameter.getType() == Request.class || parameter.isAnnotationPresent(ModelAttribute.class)) return request;
            PathVariable path = parameter.getAnnotation(PathVariable.class);
            if (path != null) return convert(request.pathVariable(path.value()), parameter.getType());
            RequestParam value = parameter.getAnnotation(RequestParam.class);
            if (value != null) {
                String text = verb.equals("GET")
                        ? request.queryValue(value.value(), value.required(), value.defaultValue())
                        : request.formValue(value.value(), value.required(), value.defaultValue());
                return convert(text, parameter.getType());
            }
            if (parameter.isAnnotationPresent(RequestBody.class) && parameter.getType() == String.class) return request.body();
            throw new IllegalArgumentException("Cannot bind controller parameter " + parameter);
        }
    }

    private static final class Router implements HttpHandler {
        private final List<Route> routes = new ArrayList<>();
        private final List<AdviceMethod> advice;

        Router(List<Object> controllers, List<Object> adviceBeans) {
            advice = adviceBeans.stream().flatMap(bean -> Arrays.stream(bean.getClass().getDeclaredMethods())
                    .filter(method -> method.isAnnotationPresent(ExceptionHandler.class))
                    .map(method -> new AdviceMethod(bean, method))).toList();
            controllers.forEach(this::register);
        }

        private void register(Object controller) {
            RequestMapping base = controller.getClass().getAnnotation(RequestMapping.class);
            String prefix = base == null ? "" : base.value();
            for (Method method : controller.getClass().getDeclaredMethods()) {
                GetMapping get = method.getAnnotation(GetMapping.class);
                PostMapping post = method.getAnnotation(PostMapping.class);
                PutMapping put = method.getAnnotation(PutMapping.class);
                DeleteMapping delete = method.getAnnotation(DeleteMapping.class);
                RequestMapping mapping = method.getAnnotation(RequestMapping.class);
                if (get != null) add("GET", prefix + get.value(), controller, method);
                if (post != null) add("POST", prefix + post.value(), controller, method);
                if (put != null) add("PUT", prefix + put.value(), controller, method);
                if (delete != null) add("DELETE", prefix + delete.value(), controller, method);
                if (mapping != null) {
                    for (RequestMethod requestMethod : mapping.method()) {
                        add(requestMethod.name(), prefix + mapping.value(), controller, method);
                    }
                }
            }
        }

        private void add(String verb, String template, Object controller, Method method) {
            if (method.getReturnType() != HttpResponse.class) {
                throw new IllegalArgumentException("Route must return HttpResponse: " + method);
            }
            List<String> names = new ArrayList<>();
            StringBuilder regex = new StringBuilder("^");
            Matcher variables = Pattern.compile("\\{([A-Za-z][A-Za-z0-9]*)}").matcher(template);
            int previous = 0;
            while (variables.find()) {
                regex.append(Pattern.quote(template.substring(previous, variables.start()))).append("([^/]+)");
                names.add(variables.group(1));
                previous = variables.end();
            }
            regex.append(Pattern.quote(template.substring(previous))).append('$');
            if (routes.stream().anyMatch(route -> route.verb().equals(verb) && route.template().equals(template))) {
                throw new IllegalArgumentException("Duplicate route: " + verb + " " + template);
            }
            routes.add(new Route(verb, template, Pattern.compile(regex.toString()), List.copyOf(names), controller, method));
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            RouteMatch match = routes.stream()
                    .map(route -> route.match(exchange.getRequestMethod(), exchange.getRequestURI().getPath()))
                    .filter(candidate -> candidate != null).findFirst().orElse(null);
            HttpResponse response;
            try {
                response = match == null ? HttpResponse.json(404, "{\"error\":\"Route not found\"}")
                        : match.route().invoke(exchange, match.variables());
            } catch (RuntimeException exception) {
                response = handleException(exception);
            }
            send(exchange, response);
        }

        private HttpResponse handleException(RuntimeException exception) {
            for (AdviceMethod handler : advice) {
                if (handler.supports(exception)) return handler.invoke(exception);
            }
            if (exception instanceof IllegalArgumentException) return HttpResponse.json(400, jsonError(exception.getMessage()));
            exception.printStackTrace();
            return HttpResponse.json(500, "{\"error\":\"Internal server error\"}");
        }
    }

    private record AdviceMethod(Object bean, Method method) {
        boolean supports(Throwable failure) {
            return Arrays.stream(method.getAnnotation(ExceptionHandler.class).value()).anyMatch(type -> type.isInstance(failure));
        }

        HttpResponse invoke(RuntimeException failure) {
            try {
                return (HttpResponse) method.invoke(bean, failure);
            } catch (IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException("Exception handler failed: " + method, exception);
            }
        }
    }

    private static final class StaticFiles implements HttpHandler {
        private final Path root;

        StaticFiles(Path root) {
            this.root = root.toAbsolutePath().normalize();
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equals("GET")) {
                send(exchange, HttpResponse.json(405, "{\"error\":\"Method not allowed\"}"));
                return;
            }
            String path = exchange.getRequestURI().getPath();
            Path file = root.resolve(path.equals("/") ? "index.html" : path.substring(1)).normalize();
            if (!file.startsWith(root) || !Files.isRegularFile(file)) {
                send(exchange, HttpResponse.json(404, "{\"error\":\"File not found\"}"));
                return;
            }
            byte[] bytes = Files.readAllBytes(file);
            exchange.getResponseHeaders().set("Content-Type", contentType(file));
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream output = exchange.getResponseBody()) { output.write(bytes); }
        }
    }

    private static final class BeanFactory {
        private final List<Class<?>> definitions;
        private final Map<Class<?>, Object> instances = new HashMap<>();
        private final Map<Class<?>, Method> factories = new HashMap<>();
        private final ArrayDeque<Class<?>> constructing = new ArrayDeque<>();

        BeanFactory(List<Class<?>> definitions) {
            this.definitions = List.copyOf(definitions);
            for (Class<?> definition : definitions) {
                if (definition.isAnnotationPresent(Configuration.class)) {
                    for (Method method : definition.getDeclaredMethods()) {
                        if (method.isAnnotationPresent(Bean.class)) factories.put(method.getReturnType(), method);
                    }
                }
            }
            definitions.forEach(this::getDefinition);
            List.copyOf(factories.keySet()).forEach(this::getDependency);
        }

        List<Object> controllers() {
            return instances.values().stream().distinct().filter(bean -> bean.getClass().isAnnotationPresent(RestController.class)
                    || bean.getClass().isAnnotationPresent(Controller.class)).toList();
        }

        List<Object> advice() {
            return instances.values().stream().distinct()
                    .filter(bean -> bean.getClass().isAnnotationPresent(ControllerAdvice.class)).toList();
        }

        private Object getDefinition(Class<?> type) {
            Object existing = instances.get(type);
            if (existing != null) return existing;
            if (!managed(type)) throw new IllegalArgumentException(type.getName() + " is not a managed type");
            if (constructing.contains(type)) throw new IllegalArgumentException("Circular dependency: " + constructing + " -> " + type.getName());
            constructing.addLast(type);
            try {
                Constructor<?> constructor = injectableConstructor(type);
                Object[] arguments = Arrays.stream(constructor.getParameterTypes()).map(this::getDependency).toArray();
                Object target = constructor.newInstance(arguments);
                Object exposed = transactionalProxy(target);
                instances.put(type, exposed);
                return exposed;
            } catch (ReflectiveOperationException exception) {
                throw new IllegalArgumentException("Cannot create bean " + type.getName(), exception);
            } finally {
                constructing.removeLast();
            }
        }

        private Object getDependency(Class<?> requiredType) {
            List<Object> existing = instances.values().stream().distinct().filter(requiredType::isInstance).toList();
            if (existing.size() == 1) return existing.getFirst();
            List<Class<?>> candidates = definitions.stream().filter(requiredType::isAssignableFrom).toList();
            if (candidates.size() == 1) return getDefinition(candidates.getFirst());
            List<Class<?>> factoryTypes = factories.keySet().stream().filter(requiredType::isAssignableFrom).toList();
            if (factoryTypes.size() == 1) return getFactoryBean(factoryTypes.getFirst());
            throw new IllegalArgumentException("Expected one bean for " + requiredType.getName());
        }

        private Object getFactoryBean(Class<?> type) {
            Object existing = instances.get(type);
            if (existing != null) return existing;
            Method method = factories.get(type);
            Object configuration = getDefinition(method.getDeclaringClass());
            Object[] arguments = Arrays.stream(method.getParameterTypes()).map(this::getDependency).toArray();
            try {
                Object bean = method.invoke(configuration, arguments);
                instances.put(type, bean);
                return bean;
            } catch (IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalArgumentException("Cannot invoke @Bean method " + method, exception);
            }
        }

        private Object transactionalProxy(Object target) {
            Class<?> type = target.getClass();
            boolean transactional = type.isAnnotationPresent(Transactional.class)
                    || Arrays.stream(type.getMethods()).anyMatch(method -> method.isAnnotationPresent(Transactional.class));
            if (!transactional) return target;
            Class<?>[] interfaces = type.getInterfaces();
            if (interfaces.length == 0) throw new IllegalArgumentException("@Transactional bean must implement an interface: " + type.getName());
            TransactionManager manager = (TransactionManager) getDependency(TransactionManager.class);
            return Proxy.newProxyInstance(type.getClassLoader(), interfaces, (proxy, method, arguments) -> {
                Method implementation = type.getMethod(method.getName(), method.getParameterTypes());
                if (!type.isAnnotationPresent(Transactional.class) && !implementation.isAnnotationPresent(Transactional.class)) {
                    return invokeTarget(target, implementation, arguments);
                }
                return manager.execute(() -> invokeTarget(target, implementation, arguments));
            });
        }

        private static Object invokeTarget(Object target, Method method, Object[] arguments) {
            try {
                return method.invoke(target, arguments);
            } catch (IllegalAccessException exception) {
                throw new IllegalStateException("Cannot invoke " + method, exception);
            } catch (InvocationTargetException exception) {
                Throwable cause = exception.getCause();
                if (cause instanceof RuntimeException runtimeException) throw runtimeException;
                throw new IllegalStateException("Bean method failed: " + method, cause);
            }
        }

        private static Constructor<?> injectableConstructor(Class<?> type) {
            List<Constructor<?>> autowired = Arrays.stream(type.getConstructors())
                    .filter(constructor -> constructor.isAnnotationPresent(Autowired.class)).toList();
            if (autowired.size() == 1) return autowired.getFirst();
            Constructor<?>[] constructors = type.getConstructors();
            if (constructors.length == 1) return constructors[0];
            throw new IllegalArgumentException(type.getName() + " needs one public constructor or one @Autowired constructor");
        }

        private static boolean managed(Class<?> type) {
            return type.isAnnotationPresent(Component.class) || type.isAnnotationPresent(Service.class)
                    || type.isAnnotationPresent(Repository.class) || type.isAnnotationPresent(Controller.class)
                    || type.isAnnotationPresent(RestController.class) || type.isAnnotationPresent(Configuration.class)
                    || type.isAnnotationPresent(ControllerAdvice.class) || type.isAnnotationPresent(SpringBootApplication.class);
        }
    }

    private static Object convert(String value, Class<?> target) {
        if (target == String.class) return value;
        if (target == long.class || target == Long.class) return Long.valueOf(value);
        if (target == int.class || target == Integer.class) return Integer.valueOf(value);
        if (target == boolean.class || target == Boolean.class) return Boolean.valueOf(value);
        if (target == BigDecimal.class) return new BigDecimal(value);
        if (target.isEnum()) return enumValue(target, value);
        throw new IllegalArgumentException("No request conversion for " + target.getName());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object enumValue(Class<?> type, String value) {
        return Enum.valueOf((Class<? extends Enum>) type, value);
    }

    private static void send(HttpExchange exchange, HttpResponse response) throws IOException {
        byte[] bytes = response.body().getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", response.contentType());
        exchange.sendResponseHeaders(response.status(), response.status() == 204 ? -1 : bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            if (response.status() != 204) output.write(bytes);
        }
    }

    private static String jsonError(String message) {
        String safe = message == null ? "Invalid request" : message.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"error\":\"" + safe + "\"}";
    }

    private static String contentType(Path file) {
        String name = file.getFileName().toString();
        if (name.endsWith(".html")) return "text/html; charset=utf-8";
        if (name.endsWith(".css")) return "text/css; charset=utf-8";
        if (name.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (name.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }
}
