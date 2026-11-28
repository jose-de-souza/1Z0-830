// expect: output
// > 0.50 1,234.50
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Trap08Fixed {
    public static void main(String[] args) {
        DecimalFormat price = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        System.out.println(price.format(0.5) + " " + price.format(1234.5));
    }
}
