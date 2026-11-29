// expect: output
// > 1250
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class Trap05 {
    public static void main(String[] args) throws ParseException {
        Number price = NumberFormat.getNumberInstance(Locale.US).parse("12,50");
        System.out.println(price);
    }
}
