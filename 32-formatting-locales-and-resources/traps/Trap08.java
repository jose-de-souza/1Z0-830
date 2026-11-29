// expect: output
// > .50 1234.50
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Trap08 {
    public static void main(String[] args) {
        DecimalFormat price = new DecimalFormat("##.00", DecimalFormatSymbols.getInstance(Locale.US));
        System.out.println(price.format(0.5) + " " + price.format(1234.5));
    }
}
