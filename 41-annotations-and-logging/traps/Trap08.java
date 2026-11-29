// expect: output
// > done
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Trap08 {
    static class Printer extends Handler {
        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.println(record.getLevel() + ": " + record.getMessage());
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
        Logger logger = Logger.getLogger("shop.stock");
        logger.setUseParentHandlers(false);
        Handler printer = new Printer();
        printer.setLevel(Level.FINE);
        logger.addHandler(printer);

        // The handler would take FINE. The logger never hands it over: its level comes from the
        // root logger, and that is INFO.
        logger.fine("stock of KB-21 is 4");
        System.out.println("done");
    }
}
