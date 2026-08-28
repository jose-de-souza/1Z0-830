import java.text.MessageFormat;
import java.text.NumberFormat;
import java.text.ParsePosition;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Currency;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;

/** Formats and parses checkout values with explicit locale rules. */
public final class LocalizedReceiptService {
    public String format(CheckoutReceipt receipt, Locale locale) {
        ResourceBundle messages = ResourceBundle.getBundle("Messages", locale);
        NumberFormat currency = NumberFormat.getCurrencyInstance(locale);
        currency.setCurrency(Currency.getInstance("CAD"));
        NumberFormat percent = NumberFormat.getPercentInstance(locale);
        DateTimeFormatter date = DateTimeFormatter
                .ofLocalizedDate(FormatStyle.LONG)
                .withLocale(locale);
        MessageFormat template = new MessageFormat(messages.getString("receipt"), locale);

        return template.format(new Object[] {
                receipt.orderId(),
                currency.format(receipt.total()),
                percent.format(receipt.completion()),
                date.format(receipt.deliveryDate())
        });
    }

    public String status(Locale locale) {
        return ResourceBundle.getBundle("Messages", locale).getString("status");
    }

    public String supportLabel(Locale locale) {
        return ResourceBundle.getBundle("Messages", locale).getString("support");
    }

    public String regionalCurrencyLabel(Locale locale) {
        return ResourceBundle.getBundle("Messages", locale).getString("currencyLabel");
    }

    public String compact(long value, Locale locale, int maximumFractionDigits) {
        NumberFormat formatter = NumberFormat.getCompactNumberInstance(
                locale, NumberFormat.Style.SHORT);
        formatter.setMaximumFractionDigits(maximumFractionDigits);
        return formatter.format(value);
    }

    public Optional<Number> parseCompletely(String text, Locale locale) {
        NumberFormat parser = NumberFormat.getNumberInstance(locale);
        ParsePosition position = new ParsePosition(0);
        Number result = parser.parse(text, position);
        if (result == null || position.getIndex() != text.length()) {
            return Optional.empty();
        }
        return Optional.of(result);
    }
}