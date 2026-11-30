// objective: Implementing Localization
// key: A, C
// expect: output
// > true false true false false
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q37 {
    public static void main(String[] args) throws ParseException {
        boolean a = NumberFormat.getCurrencyInstance(Locale.US).format(1234.5).equals("$1,234.50");
        boolean b = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT).format(1500).equals("1.5K");
        boolean c = NumberFormat.getInstance(Locale.US).parse("12abc").intValue() == 12;
        boolean d = NumberFormat.getIntegerInstance(Locale.US).format(2.5).equals("3");
        boolean e = DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.of(2025, 3, 9)).equals("2025-3-9");
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
