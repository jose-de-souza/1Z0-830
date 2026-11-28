// expect: output
// > 9,876.543 02 8% 200% 9.876,5
import java.text.NumberFormat;
import java.util.Locale;

public class Q02 {
    public static void main(String[] args) {
        NumberFormat number = NumberFormat.getNumberInstance(Locale.US);
        NumberFormat integer = NumberFormat.getIntegerInstance(Locale.US);
        NumberFormat percent = NumberFormat.getPercentInstance(Locale.US);
        NumberFormat german = NumberFormat.getNumberInstance(Locale.GERMANY);
        System.out.println(number.format(9876.54321) + " " + integer.format(0.5) + integer.format(1.5) + " "
                + percent.format(0.085) + " " + percent.format(2) + " " + german.format(9876.5));
    }
}
