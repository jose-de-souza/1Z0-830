import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class LogMessages {
    static class Printer extends Handler {
        private final SimpleFormatter formatter = new SimpleFormatter();

        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                String thrown = record.getThrown() == null ? "" : " [" + record.getThrown() + "]";
                System.out.println(record.getLevel() + ": " + formatter.formatMessage(record) + thrown);
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    static int reports = 0;

    static String report() {
        reports++;
        return "report " + reports;
    }

    public static void main(String[] args) {
        Logger logger = Logger.getLogger("shop.billing");
        logger.setUseParentHandlers(false);
        logger.addHandler(new Printer());
        logger.setLevel(Level.INFO);

        logger.log(Level.INFO, "plain message");
        logger.log(Level.INFO, "order {0} shipped", "O-17");
        logger.log(Level.INFO, "order {0} has {1} lines", new Object[] {"O-17", 3});
        logger.log(Level.WARNING, "payment failed", new IllegalStateException("card declined"));

        // FINE is below the logger's level. The text is built all the same, and then thrown away.
        logger.fine("eager: " + report());
        // A supplier is asked only if the record will be logged.
        logger.fine(() -> "lazy: " + report());
        logger.info(() -> "lazy: " + report());
        System.out.println("report() ran " + reports + " times");

        System.out.println(logger.isLoggable(Level.FINE) + " " + logger.isLoggable(Level.INFO) + " "
                + logger.isLoggable(Level.SEVERE));
    }
}
