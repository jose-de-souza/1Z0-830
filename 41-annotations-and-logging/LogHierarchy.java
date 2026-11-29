import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class LogHierarchy {
    static class Printer extends Handler {
        private final String name;

        Printer(String name) {
            this.name = name;
        }

        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.println(name + " got " + record.getLevel() + " from " + record.getLoggerName() + ": "
                        + record.getMessage());
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    public static void main(String[] args) {
        Logger shop = Logger.getLogger("shop");
        Logger orders = Logger.getLogger("shop.orders");
        Logger mail = Logger.getLogger("shop.orders.mail");

        System.out.println(Logger.getLogger("shop.orders") == orders);
        System.out.println(mail.getParent().getName() + " " + orders.getParent().getName() + " ["
                + shop.getParent().getName() + "]");

        shop.setUseParentHandlers(false);
        shop.addHandler(new Printer("shop handler"));
        orders.addHandler(new Printer("orders handler"));

        shop.setLevel(Level.WARNING);
        System.out.println(mail.getLevel() + " " + mail.isLoggable(Level.INFO) + " " + mail.isLoggable(Level.WARNING));

        mail.info("not logged");
        mail.warning("mail server slow");

        orders.setLevel(Level.FINE);
        mail.fine("now logged");
        shop.fine("still not logged");
    }
}
