// expect: output
// > 12.5
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class Trap05Fixed {
    public static void main(String[] args) throws ParseException {
        Number price = NumberFormat.getNumberInstance(Locale.GERMANY).parse("12,50");
        System.out.println(price);
    }
}
