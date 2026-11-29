// expect: output
// > true false true false true INFO
import java.util.logging.Level;
import java.util.logging.Logger;

public class Q10 {
    public static void main(String[] args) {
        Logger logger = Logger.getLogger("quiz.ten");
        logger.setLevel(Level.CONFIG);
        System.out.print(logger.isLoggable(Level.INFO) + " ");
        System.out.print(logger.isLoggable(Level.FINE) + " ");
        System.out.print(logger.isLoggable(Level.CONFIG) + " ");
        System.out.print((Level.SEVERE.intValue() < Level.WARNING.intValue()) + " ");
        logger.setLevel(Level.ALL);
        System.out.print(logger.isLoggable(Level.FINEST) + " ");
        System.out.println(Logger.getLogger("").getLevel());
    }
}
