// expect: output
// > order {0} has {1} lines | order O-1 has 2 lines | 3
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Q09 {
    static int calls = 0;

    static String text(String value) {
        calls++;
        return value;
    }

    public static void main(String[] args) {
        Logger logger = Logger.getLogger("quiz.nine");
        logger.setUseParentHandlers(false);
        logger.setLevel(Level.INFO);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                System.out.print(record.getMessage() + " | " + new SimpleFormatter().formatMessage(record) + " | ");
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });

        logger.fine(text("a"));
        logger.fine(() -> text("b"));
        logger.log(Level.FINE, text("c"), text("d"));
        logger.log(Level.INFO, "order {0} has {1} lines", new Object[] {"O-1", 2});
        logger.config(() -> text("e"));
        System.out.println(calls);
    }
}
