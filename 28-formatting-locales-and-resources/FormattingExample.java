import java.text.MessageFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.ResourceBundle;
/** Contrasts default and configured compact formatting before localizing a message. */
public class FormattingExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        Locale locale = Locale.forLanguageTag("fr-CA");
        NumberFormat defaultCompact = NumberFormat.getCompactNumberInstance(
            Locale.US, NumberFormat.Style.SHORT);
        NumberFormat fractionalCompact = NumberFormat.getCompactNumberInstance(
            Locale.US, NumberFormat.Style.SHORT);
        fractionalCompact.setMaximumFractionDigits(1);
        NumberFormat currency = NumberFormat.getCurrencyInstance(locale);
        NumberFormat percentage = NumberFormat.getPercentInstance(locale);
        DateTimeFormatter date = DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(locale);
        ResourceBundle messages = ResourceBundle.getBundle("Messages", locale);
        MessageFormat message = new MessageFormat(messages.getString("summary"), locale);

        System.out.println("default compact=" + defaultCompact.format(12_500));
        System.out.println("fractional compact=" + fractionalCompact.format(12_500));
        System.out.println(message.format(new Object[] {
                currency.format(12.5),
                percentage.format(0.25),
                date.format(LocalDate.of(2026, 1, 2))
        }));
    }
}