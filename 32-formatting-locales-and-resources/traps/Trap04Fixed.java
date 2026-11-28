// expect: output
// > 12
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;

public class Trap04Fixed {
    public static void main(String[] args) throws ParseException {
        Number quantity = NumberFormat.getNumberInstance(Locale.US).parse("12");
        System.out.println(quantity);
    }
}
