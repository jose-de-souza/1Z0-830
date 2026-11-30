import dev.education.springmini.ApplicationContext;
import dev.education.springmini.Bean;
import dev.education.springmini.Component;
import dev.education.springmini.Configuration;
import dev.education.springmini.MiniApplication;
import dev.education.springmini.Service;
import dev.education.springmini.TransactionManager;
import dev.education.springmini.Transactional;
import java.util.function.Supplier;

public class Container {
    public interface Mailer {
        void send(String text);
    }

    @Component
    public static class ConsoleMailer implements Mailer {
        public ConsoleMailer() {
            System.out.println("created ConsoleMailer");
        }

        @Override
        public void send(String text) {
            System.out.println("  mail: " + text);
        }
    }

    public interface Signup {
        void register(String name);

        void registerAll(String... names);
    }

    @Service
    public static class SignupService implements Signup {
        private final Mailer mailer;

        public SignupService(Mailer mailer) {
            this.mailer = mailer;
            System.out.println("created SignupService with a " + mailer.getClass().getSimpleName());
        }

        @Override
        @Transactional
        public void register(String name) {
            mailer.send("welcome, " + name);
        }

        @Override
        public void registerAll(String... names) {
            for (String name : names) {
                register(name);
            }
        }
    }

    @Configuration
    public static class Settings {
        public Settings() {
        }

        @Bean
        public TransactionManager transactionManager() {
            return new TransactionManager() {
                @Override
                public <T> T execute(Supplier<T> work) {
                    System.out.println("  begin");
                    T result = work.get();
                    System.out.println("  commit");
                    return result;
                }
            };
        }
    }

    public static void main(String[] args) {
        // SignupService is listed first and needs a Mailer: the container creates the mailer first.
        ApplicationContext context = MiniApplication.context(SignupService.class, ConsoleMailer.class, Settings.class);
        Signup signup = context.getBean(Signup.class);
        System.out.println("the bean is a SignupService: " + (signup instanceof SignupService));
        System.out.println("register through the proxy");
        signup.register("Ada");
        System.out.println("registerAll, which calls register from inside");
        signup.registerAll("Grace", "Linus");
    }
}
