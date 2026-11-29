// expect: output
// > 7 7.0 008 1,234,567 .13 0
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class Q04 {
    public static void main(String[] args) {
        DecimalFormatSymbols us = DecimalFormatSymbols.getInstance(Locale.US);
        System.out.println(new DecimalFormat("#.#", us).format(7.0) + " " + new DecimalFormat("0.0", us).format(7.0)
                + " " + new DecimalFormat("000", us).format(7.6) + " " + new DecimalFormat("#,###", us).format(1234567)
                + " " + new DecimalFormat("#.00", us).format(0.126) + " " + new DecimalFormat("#", us).format(0.4));
    }
}
