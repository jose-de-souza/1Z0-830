package springmini;

import dev.education.springmini.ApplicationContext;
import dev.education.springmini.Bean;
import dev.education.springmini.Component;
import dev.education.springmini.Configuration;
import dev.education.springmini.ControllerAdvice;
import dev.education.springmini.DeleteMapping;
import dev.education.springmini.ExceptionHandler;
import dev.education.springmini.GetMapping;
import dev.education.springmini.HttpResponse;
import dev.education.springmini.MiniApplication;
import dev.education.springmini.PathVariable;
import dev.education.springmini.PostMapping;
import dev.education.springmini.RequestMapping;
import dev.education.springmini.RequestParam;
import dev.education.springmini.ResponseStatus;
import dev.education.springmini.RestController;
import dev.education.springmini.RunningApplication;
import dev.education.springmini.Service;
import dev.education.springmini.SpringBootApplication;
import dev.education.springmini.TransactionManager;
import dev.education.springmini.Transactional;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Tests springboot-mini alone, with beans of its own and through its public API only. */
public final class SpringMiniTest {
    /** What the recording transaction manager saw, in order. */
    static final List<String> LOG = new ArrayList<>();

    public interface Clock {
        String now();
    }

    @Component
    public static final class FixedClock implements Clock {
        public FixedClock() {
        }

        @Override
        public String now() {
            return "noon";
        }
    }

    @Component
    public static final class OtherClock implements Clock {
        public OtherClock() {
        }

        @Override
        public String now() {
            return "midnight";
        }
    }

    @Service
    public static final class Greeter {
        final Clock clock;

        public Greeter(Clock clock) {
            this.clock = clock;
        }
    }

    @Service
    public static final class Reporter {
        final Clock clock;
        final Greeter greeter;
        final String title;

        public Reporter(Clock clock, Greeter greeter, String title) {
            this.clock = clock;
            this.greeter = greeter;
            this.title = title;
        }
    }

    @Configuration
    public static final class Settings {
        public Settings() {
        }

        @Bean
        public String title(Clock clock) {
            return "Report at " + clock.now();
        }

        @Bean
        public TransactionManager transactionManager() {
            return new TransactionManager() {
                @Override
                public <T> T execute(Supplier<T> work) {
                    LOG.add("begin");
                    try {
                        T result = work.get();
                        LOG.add("commit");
                        return result;
                    } catch (RuntimeException exception) {
                        LOG.add("rollback");
                        throw exception;
                    }
                }
            };
        }
    }

    @Component
    public static final class Chicken {
        public Chicken(Egg egg) {
        }
    }

    @Component
    public static final class Egg {
        public Egg(Chicken chicken) {
        }
    }

    public interface Ledger {
        String post(int amount);

        String balance();

        String postTwice(int amount);
    }

    @Service
    public static final class LedgerService implements Ledger {
        public LedgerService() {
        }

        @Override
        @Transactional
        public String post(int amount) {
            if (amount < 0) {
                throw new IllegalArgumentException("negative amount");
            }
            LOG.add("post " + amount);
            return "posted " + amount;
        }

        @Override
        public String balance() {
            LOG.add("balance");
            return "0";
        }

        /** Not transactional itself; its calls to post go to this object, not to the proxy. */
        @Override
        public String postTwice(int amount) {
            return post(amount) + ", " + this.post(amount);
        }
    }

    @Service
    public static final class NoInterface {
        public NoInterface() {
        }

        @Transactional
        public void work() {
        }
    }

    public enum Size { SMALL, LARGE }

    @SpringBootApplication
    public static final class TestApplication {
        public TestApplication() {
        }
    }

    @RestController
    @RequestMapping("/api/items")
    public static final class ItemController {
        private final Ledger ledger;

        public ItemController(Ledger ledger) {
            this.ledger = ledger;
        }

        @GetMapping("/{id}")
        public HttpResponse item(@PathVariable("id") long id,
                @RequestParam(value = "size", required = false, defaultValue = "SMALL") Size size) {
            return HttpResponse.json(200, "{\"id\":" + id + ",\"size\":\"" + size + "\"}");
        }

        @PostMapping("")
        @ResponseStatus(201)
        public HttpResponse create(@RequestParam("amount") int amount) {
            return HttpResponse.json(200, "{\"result\":\"" + ledger.post(amount) + "\"}");
        }

        @DeleteMapping("/{id}")
        public HttpResponse delete(@PathVariable("id") long id) {
            throw new UnsupportedOperationException("items stay");
        }

        @GetMapping("/broken")
        public HttpResponse broken() {
            throw new IllegalStateException("a bug");
        }
    }

    @ControllerAdvice
    public static final class Advice {
        public Advice() {
        }

        @ExceptionHandler(UnsupportedOperationException.class)
        public HttpResponse refused(UnsupportedOperationException exception) {
            return HttpResponse.json(405, "{\"error\":\"" + exception.getMessage() + "\"}");
        }
    }

    private SpringMiniTest() {
    }

    public static void main(String[] args) throws Exception {
        injection();
        refusedConfigurations();
        transactionalProxy();
        http();
        System.out.println("SpringMiniTest passed");
    }

    private static void injection() {
        ApplicationContext context = MiniApplication.context(
                Reporter.class, Greeter.class, FixedClock.class, Settings.class);
        Reporter reporter = context.getBean(Reporter.class);
        require(reporter.clock == context.getBean(Clock.class) && reporter.greeter.clock == reporter.clock,
                "one FixedClock for everybody who asks for a Clock");
        require(reporter.greeter == context.getBean(Greeter.class), "a class listed after its user is still created first");
        require(reporter.title.equals("Report at noon"), "a @Bean method gets its own parameter injected");
        ok("the container creates each bean once and passes it to every constructor that asks for its type");
    }

    private static void refusedConfigurations() {
        require(messageOf(() -> MiniApplication.context(Greeter.class, FixedClock.class, OtherClock.class))
                .contains("Expected one bean for " + Clock.class.getName() + ", found several"), "two clocks");
        require(messageOf(() -> MiniApplication.context(Greeter.class))
                .contains("Expected one bean for " + Clock.class.getName() + ", found none"), "no clock");
        require(messageOf(() -> MiniApplication.context(Chicken.class, Egg.class)).contains("Circular dependency"),
                "chicken and egg");
        require(messageOf(() -> MiniApplication.context(String.class)).contains("is not a managed type"),
                "a class without a stereotype annotation");
        require(messageOf(() -> MiniApplication.context(NoInterface.class, Settings.class, FixedClock.class))
                .contains("@Transactional bean must implement an interface"), "a transactional class without interface");
        ok("a missing bean, two candidates, a circle and a proxy without interface are refused at the start");
    }

    private static void transactionalProxy() {
        ApplicationContext context = MiniApplication.context(LedgerService.class, Settings.class, FixedClock.class);
        Ledger ledger = context.getBean(Ledger.class);
        require(!(ledger instanceof LedgerService) && java.lang.reflect.Proxy.isProxyClass(ledger.getClass()),
                "the bean handed out is a proxy, not the LedgerService");

        LOG.clear();
        require(ledger.post(5).equals("posted 5") && LOG.equals(List.of("begin", "post 5", "commit")),
                "an annotated method runs between begin and commit");
        LOG.clear();
        ledger.balance();
        require(LOG.equals(List.of("balance")), "a method without the annotation runs without a transaction");
        LOG.clear();
        try {
            ledger.post(-1);
            throw new AssertionError("Failed: no exception");
        } catch (IllegalArgumentException expected) {
            require(expected.getMessage().equals("negative amount") && LOG.equals(List.of("begin", "rollback")),
                    "the method's own exception arrives, after the rollback");
        }
        LOG.clear();
        ledger.postTwice(7);
        require(LOG.equals(List.of("post 7", "post 7")), "calls from inside the object do not pass the proxy");
        ok("the proxy runs @Transactional methods in a transaction, and only calls that come through it");
    }

    private static void http() throws Exception {
        try (RunningApplication application = MiniApplication.run(TestApplication.class, 0, Path.of("web"),
                ItemController.class, Advice.class, LedgerService.class, Settings.class, FixedClock.class)) {
            String base = "http://localhost:" + application.port();
            require(send("GET", base + "/api/items/7?size=LARGE", "").equals("200 {\"id\":7,\"size\":\"LARGE\"}"),
                    "path variable, query parameter and enum");
            require(send("GET", base + "/api/items/7", "").equals("200 {\"id\":7,\"size\":\"SMALL\"}"), "default value");
            require(send("POST", base + "/api/items", "amount=5").equals("201 {\"result\":\"posted 5\"}"),
                    "form parameter and @ResponseStatus");
            require(send("POST", base + "/api/items", "").equals("400 {\"error\":\"Missing form field: amount\"}"),
                    "a missing parameter");
            require(send("GET", base + "/api/items/seven", "").startsWith("400 "), "text where a number is needed");
            require(send("DELETE", base + "/api/items/7", "").equals("405 {\"error\":\"items stay\"}"),
                    "an @ExceptionHandler chooses the answer");
            require(send("GET", base + "/api/nowhere", "").startsWith("404 "), "no route");
            require(send("PUT", base + "/api/items/7", "").startsWith("404 "), "a path with another method");
        }
        ok("requests reach controller methods with converted parameters, and exceptions become statuses");
    }

    private static String send(String method, String uri, String form) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(uri))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .method(method, HttpRequest.BodyPublishers.ofString(form)).build();
        java.net.http.HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, java.net.http.HttpResponse.BodyHandlers.ofString());
        return response.statusCode() + " " + response.body();
    }

    private static String messageOf(Runnable start) {
        try {
            start.run();
            return "started";
        } catch (IllegalArgumentException refused) {
            return String.valueOf(refused.getMessage());
        }
    }

    private static void require(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError("Failed: " + description);
        }
    }

    private static void ok(String description) {
        System.out.println("ok  " + description);
    }
}
