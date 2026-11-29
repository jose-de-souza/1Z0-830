import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class LogLevels {
    /** Prints records to standard output, without date and time, so that the output is always the same. */
    static class Printer extends Handler {
        private final String name;

        Printer(String name) {
            this.name = name;
        }

        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.println(name + " " + record.getLevel() + ": " + record.getMessage());
            }
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    }

    static void logAll(Logger logger) {
        logger.severe("disk full");
        logger.warning("disk almost full");
        logger.info("order shipped");
        logger.config("region is EU");
        logger.fine("3 lines in order");
        logger.finer("entering total()");
        logger.finest("line 1 is KB-21");
    }

    public static void main(String[] args) {
        Logger logger = Logger.getLogger("shop.orders");
        logger.setUseParentHandlers(false);
        Handler printer = new Printer("out");
        logger.addHandler(printer);

        System.out.println("-- logger level not set, handler ALL");
        logAll(logger);

        System.out.println("-- logger FINE, handler ALL");
        logger.setLevel(Level.FINE);
        logAll(logger);

        System.out.println("-- logger FINE, handler WARNING");
        printer.setLevel(Level.WARNING);
        logAll(logger);

        System.out.println("-- logger OFF");
        logger.setLevel(Level.OFF);
        logAll(logger);

        System.out.println(Level.SEVERE.intValue() + " " + Level.WARNING.intValue() + " " + Level.INFO.intValue() + " "
                + Level.CONFIG.intValue() + " " + Level.FINE.intValue() + " " + Level.FINER.intValue() + " "
                + Level.FINEST.intValue());
    }
}
