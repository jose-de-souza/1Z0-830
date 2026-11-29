// expect: output
// > Receipt []
// > Order O-300: $1,234.50 due on Jun 5, 2026
// > Paid: 25% - Thank you
// > Quittung [de]
// > Bestellung O-300: 1.234,50~EUR zahlbar am 05.06.2026
// > Bezahlt: 25~% - Thank you
// > Quittung [de]
// > Bestellung O-300: EUR~1.234,50 zahlbar am 05.06.2026
// > Bezahlt: 25~% - Thank you
// > Friday, 5 June 2026 | 05.06.26 | true
// files: Receipt.properties Receipt_de.properties
import java.text.MessageFormat;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;
import java.util.ResourceBundle;

public class ReceiptPrinter {
    static String ascii(String text) {
        return text.replace(' ', '~').replace(' ', '~').replace("€", "EUR");
    }

    static void print(String orderId, double amount, double paidShare, LocalDate due, Locale locale) {
        ResourceBundle texts = ResourceBundle.getBundle("Receipt", locale);
        NumberFormat money = NumberFormat.getCurrencyInstance(locale);
        NumberFormat percent = NumberFormat.getPercentInstance(locale);
        DateTimeFormatter date = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale);

        System.out.println(texts.getString("title") + " [" + texts.getLocale() + "]");
        System.out.println(ascii(MessageFormat.format(texts.getString("line"), orderId, money.format(amount),
                due.format(date))));
        System.out.println(ascii(MessageFormat.format(texts.getString("paid"), percent.format(paidShare))) + " - "
                + texts.getString("thanks"));
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        LocalDate due = LocalDate.of(2026, 6, 5);
        print("O-300", 1234.5, 0.25, due, Locale.US);
        print("O-300", 1234.5, 0.25, due, Locale.GERMANY);
        print("O-300", 1234.5, 0.25, due, Locale.of("de", "AT"));
        System.out.println(due.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.US)) + " | "
                + due.format(DateTimeFormatter.ofPattern("dd.MM.yy")) + " | "
                + LocalDate.parse("05.06.2026", DateTimeFormatter.ofPattern("dd.MM.yyyy")).equals(due));
    }
}
