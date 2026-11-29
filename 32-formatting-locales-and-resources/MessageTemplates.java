import java.text.MessageFormat;
import java.util.Locale;

/** Fills values into message templates. */
public class MessageTemplates {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.out.println(MessageFormat.format("Order {0} has {1} items", "O-300", 3));
        System.out.println(MessageFormat.format("{1} items in order {0}; again: {0}", "O-300", 3));
        System.out.println(MessageFormat.format("{0} and {2}, but no value for {1}", "a"));
        System.out.println(MessageFormat.format("Total: {0}", 1234567.5));
        System.out.println(MessageFormat.format("Total: {0,number,#.##} or {0,number,currency}", 1234567.5));
        System.out.println(MessageFormat.format("It's {0}", "lost"));
        System.out.println(MessageFormat.format("It''s {0} and '{1}' stays", "kept", "x"));

        MessageFormat german = new MessageFormat("Summe: {0}", Locale.GERMANY);
        System.out.println(german.format(new Object[] {1234567.5}));
        System.out.println(String.format("Order %s has %d items, %.1f kg", "O-300", 3, 2.25));
    }
}
