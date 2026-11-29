// expect: output
// > null true B B C C end
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

public class Q08 {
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
        Logger parent = Logger.getLogger("quiz.eight");
        Logger child = Logger.getLogger("quiz.eight.child");
        parent.setUseParentHandlers(false);
        parent.setLevel(Level.WARNING);
        parent.addHandler(new Printer());
        child.addHandler(new Printer());

        System.out.print(child.getLevel() + " " + (child.getParent() == parent) + " ");
        child.info("A");
        child.warning("B");
        child.setLevel(Level.INFO);
        child.info("C");
        parent.info("D");
        System.out.println("end");
    }
}
