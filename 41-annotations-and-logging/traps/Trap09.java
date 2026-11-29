// expect: output
// > counted
// > INFO: started
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Trap09 {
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

    static String countStock() {
        System.out.println("counted");
        return "4 items";
    }

    public static void main(String[] args) {
        Logger logger = Logger.getLogger("shop.stock");
        logger.setUseParentHandlers(false);
        logger.addHandler(new Printer());

        // FINE is not logged, but the argument is computed before the call.
        logger.fine("stock: " + countStock());
        logger.info("started");
    }
}
