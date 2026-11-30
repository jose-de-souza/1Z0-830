// objective: Implementing Localization
// key: A, C
// expect: output
// > true false true false false
import java.text.NumberFormat;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q25 {
    public static void main(String[] args) throws ParseException {
        boolean a = NumberFormat.getInstance(Locale.US).format(1234.5).equals("1,234.5");
        boolean b = NumberFormat.getPercentInstance(Locale.US).format(0.256).equals("25.6%");
        boolean c = String.format(Locale.GERMANY, "%,.2f", 1234.5).equals("1.234,50");
        boolean d = NumberFormat.getInstance(Locale.GERMANY).parse("1.5").doubleValue() == 1.5;
        boolean e = DateTimeFormatter.ofPattern("MMMM d", Locale.US).format(LocalDate.of(2025, 3, 9)).equals("Mar 9");
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
