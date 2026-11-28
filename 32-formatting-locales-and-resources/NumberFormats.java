import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

/** Formats and parses numbers, percentages and amounts of money for two locales. */
public class NumberFormats {
    static String ascii(String text) {
        return text.replace(' ', '~').replace(' ', '~').replace("€", "EUR");
    }

    public static void main(String[] args) throws ParseException {
        double amount = 1234567.891;
        for (Locale locale : new Locale[] {Locale.US, Locale.GERMANY}) {
            System.out.println(locale + ": " + ascii(NumberFormat.getNumberInstance(locale).format(amount)) + " | "
                    + ascii(NumberFormat.getIntegerInstance(locale).format(amount)) + " | "
                    + ascii(NumberFormat.getCurrencyInstance(locale).format(amount)) + " | "
                    + ascii(NumberFormat.getPercentInstance(locale).format(0.756)));
        }

        NumberFormat integer = NumberFormat.getIntegerInstance(Locale.US);
        System.out.println(integer.format(2.5) + " " + integer.format(3.5) + " " + integer.format(-2.5) + " "
                + integer.format(2.51));

        NumberFormat twoDigits = NumberFormat.getNumberInstance(Locale.US);
        twoDigits.setMinimumFractionDigits(2);
        twoDigits.setMaximumFractionDigits(2);
        System.out.println(twoDigits.format(5) + " " + twoDigits.format(5.678) + " " + twoDigits.format(0.005));

        NumberFormat compact = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
        NumberFormat compactLong = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.LONG);
        System.out.println(compact.format(999) + " " + compact.format(1_400) + " " + compact.format(1_600) + " "
                + compact.format(12_500) + " " + compact.format(7_800_000) + " | " + compactLong.format(1_600)
                + " | " + compactLong.format(7_800_000));

        NumberFormat us = NumberFormat.getNumberInstance(Locale.US);
        NumberFormat german = NumberFormat.getNumberInstance(Locale.GERMANY);
        System.out.println(us.parse("1,234.5") + " " + german.parse("1.234,5") + " " + us.parse("1.234,5") + " "
                + us.parse("42abc") + " " + NumberFormat.getPercentInstance(Locale.US).parse("75%") + " "
                + NumberFormat.getCurrencyInstance(Locale.US).parse("$12.50"));
        try {
            us.parse("abc");
        } catch (ParseException problem) {
            System.out.println(problem.getMessage());
        }
    }
}
