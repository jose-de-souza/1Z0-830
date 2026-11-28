// expect: output
// > 950 1K 2K 2K 3M 3 million
import java.text.NumberFormat;
import java.util.Locale;

public class Q03 {
    public static void main(String[] args) {
        NumberFormat shortForm = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.SHORT);
        NumberFormat longForm = NumberFormat.getCompactNumberInstance(Locale.US, NumberFormat.Style.LONG);
        System.out.println(shortForm.format(950) + " " + shortForm.format(1_499) + " " + shortForm.format(1_500)
                + " " + shortForm.format(2_500) + " " + shortForm.format(3_200_000) + " "
                + longForm.format(3_200_000));
    }
}
