// expect: output
// > INFO: checking KB-21 with 3 rules
// > WARNING: KB-21 fails rule 2
// > INFO: checking MS-10 with 3 rules
// > SEVERE: MS-10 could not be checked [java.lang.IllegalArgumentException: negative stock]
// > INFO: checking HD-5 with 3 rules
// > CONFIG: passed: HD-5 has stock 40
// > [KB-21: rule 2, MS-10: error]
// > 1 descriptions built
// > old check: true
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class StockAudit {
    @FunctionalInterface
    interface StockRule {
        boolean accepts(int stock);

        default StockRule and(StockRule other) {
            return stock -> accepts(stock) && other.accepts(stock);
        }
    }

    record Item(String code, int stock) {
        @Override
        public String toString() {
            return code;
        }
    }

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

    private static final Logger LOGGER = Logger.getLogger("shop.stock.audit");

    static int descriptions = 0;

    static String describe(Item item) {
        descriptions++;
        return item.code() + " has stock " + item.stock();
    }

    /** Returns the number of the first rule that rejects the stock, or 0 if all accept it. */
    @SafeVarargs
    static <R extends StockRule> int firstFailing(int stock, R... rules) {
        if (stock < 0) {
            throw new IllegalArgumentException("negative stock");
        }
        for (int i = 0; i < rules.length; i++) {
            if (!rules[i].accepts(stock)) {
                return i + 1;
            }
        }
        return 0;
    }

    @SuppressWarnings("deprecation")
    static boolean oldCheck(Item item) {
        return LegacyChecks.passes(item.stock());
    }

    public static void main(String[] args) {
        LOGGER.setUseParentHandlers(false);
        LOGGER.addHandler(new Printer());
        LOGGER.setLevel(Level.CONFIG);

        StockRule positive = stock -> stock > 0;
        StockRule reserve = stock -> stock >= 5;
        StockRule notTooMany = stock -> stock <= 500;

        List<String> findings = new ArrayList<>();
        for (Item item : List.of(new Item("KB-21", 3), new Item("MS-10", -1), new Item("HD-5", 40))) {
            LOGGER.fine(() -> "about to check: " + describe(item));
            LOGGER.log(Level.INFO, "checking {0} with {1} rules", new Object[] {item, 3});
            try {
                int failing = firstFailing(item.stock(), positive, reserve, notTooMany);
                if (failing > 0) {
                    LOGGER.log(Level.WARNING, "{0} fails rule {1}", new Object[] {item, failing});
                    findings.add(item + ": rule " + failing);
                } else {
                    LOGGER.config(() -> "passed: " + describe(item));
                }
            } catch (IllegalArgumentException e) {
                LOGGER.log(Level.SEVERE, item + " could not be checked", e);
                findings.add(item + ": error");
            }
        }
        System.out.println(findings);
        System.out.println(descriptions + " descriptions built");
        System.out.println("old check: " + oldCheck(new Item("KB-21", 3)));
    }
}

class LegacyChecks {
    private LegacyChecks() {
    }

    /**
     * @deprecated use {@code StockAudit.firstFailing}, which says which rule failed.
     */
    @Deprecated(since = "2.0")
    static boolean passes(int stock) {
        return stock > 0;
    }
}
