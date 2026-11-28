// expect: does not compile
// message: unreported exception ParseException; must be caught or declared to be thrown
import java.text.NumberFormat;
import java.util.Locale;

public class Trap04 {
    public static void main(String[] args) {
        Number quantity = NumberFormat.getNumberInstance(Locale.US).parse("12");
        System.out.println(quantity);
    }
}
