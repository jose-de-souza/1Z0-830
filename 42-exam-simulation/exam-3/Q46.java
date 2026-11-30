// objective: Implementing Localization
// key: D
// expect: output
// > 1.234.567 50% 1,5 1,234.50 004.2
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Locale;

public class Q46 {
    public static void main(String[] args) {
        DecimalFormatSymbols us = DecimalFormatSymbols.getInstance(Locale.US);
        System.out.println(String.format(Locale.GERMANY, "%,d", 1234567) + " "
                + NumberFormat.getPercentInstance(Locale.US).format(0.5) + " "
                + NumberFormat.getInstance(Locale.GERMANY).format(1.5) + " "
                + new DecimalFormat("#,##0.00", us).format(1234.5) + " "
                + new DecimalFormat("000.#", us).format(4.25));
    }
}
