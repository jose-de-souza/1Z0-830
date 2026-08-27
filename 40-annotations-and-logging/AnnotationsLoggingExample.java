import java.util.List;
import java.util.ArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AnnotationsLoggingExample {
    private static final Logger LOGGER = Logger.getLogger(AnnotationsLoggingExample.class.getName());

    @FunctionalInterface
    interface Parser<T> {
        T parse(String text);
    }

    static class BaseFormatter {
        String format(String value) {
            return value.strip();
        }
    }

    static final class UpperFormatter extends BaseFormatter {
        @Override
        String format(String value) {
            return value.strip().toUpperCase();
        }
    }

    @Deprecated(since = "21", forRemoval = false)
    static String legacyFormat(String value) {
        return value.trim();
    }

    @SafeVarargs
    static <T> List<T> immutableValues(T... values) {
        List<T> copy = new ArrayList<>(values.length);
        for (T value : values) {
            copy.add(value);
        }
        return List.copyOf(copy);
    }

    @SuppressWarnings("deprecation")
    public static void main(String[] arguments) {
        Parser<Integer> parser = Integer::parseInt;
        LOGGER.log(Level.INFO, "Parsing {0} values", arguments.length);

        try {
            int value = parser.parse(arguments.length == 0 ? "21" : arguments[0]);
            LOGGER.log(Level.INFO, "Parsed value: {0}", value);
        } catch (NumberFormatException exception) {
            LOGGER.log(Level.WARNING, "Invalid integer input", exception);
        }

        System.out.println(new UpperFormatter().format(" java "));
        System.out.println(legacyFormat(" legacy "));
        System.out.println(immutableValues("annotation", "logging"));
    }
}