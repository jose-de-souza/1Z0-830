import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formats numbers with patterns of # and 0. */
public class DecimalPatterns {
    public static void main(String[] args) {
        DecimalFormatSymbols us = DecimalFormatSymbols.getInstance(Locale.US);
        String[] patterns = {"#", "0", "#.##", "0.00", "000.0", "#,###.#", "#,##0.00", "$#,##0.00", "#%"};
        double[] values = {1234.567, 0.5, 5};
        for (String pattern : patterns) {
            DecimalFormat format = new DecimalFormat(pattern, us);
            StringBuilder line = new StringBuilder(String.format("%-10s", pattern));
            for (double value : values) {
                line.append(" [").append(format.format(value)).append(']');
            }
            System.out.println(line);
        }
        DecimalFormat german = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.GERMANY));
        System.out.println(german.format(1234.567));
    }
}
