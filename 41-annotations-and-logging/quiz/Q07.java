// expect: output
// > A B E end
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Q07 {
    static class Printer extends Handler {
        @Override
        public void publish(LogRecord record) {
            if (isLoggable(record)) {
                System.out.print(record.getMessage() + " ");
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
        Logger logger = Logger.getLogger("quiz.seven");
        logger.setUseParentHandlers(false);
        Handler printer = new Printer();
        logger.addHandler(printer);

        logger.setLevel(Level.FINE);
        printer.setLevel(Level.INFO);
        logger.severe("A");
        logger.info("B");
        logger.config("C");
        logger.fine("D");

        logger.setLevel(Level.WARNING);
        printer.setLevel(Level.ALL);
        logger.warning("E");
        logger.info("F");
        logger.finest("G");
        System.out.println("end");
    }
}
