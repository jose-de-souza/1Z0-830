// expect: output
// > 3.75/375 375/3.75 37/37 ParseException
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class Q05 {
    public static void main(String[] args) {
        NumberFormat us = NumberFormat.getNumberInstance(Locale.US);
        NumberFormat german = NumberFormat.getNumberInstance(Locale.GERMANY);
        String[] texts = {"3.75", "3,75", "37x5", "x375"};
        for (String text : texts) {
            try {
                System.out.print(us.parse(text) + "/" + german.parse(text) + " ");
            } catch (ParseException problem) {
                System.out.print("ParseException ");
            }
        }
        System.out.println();
    }
}
