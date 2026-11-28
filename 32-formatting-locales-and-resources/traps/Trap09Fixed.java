// expect: output
// > 75%
import java.text.NumberFormat;
import java.util.Locale;

public class Trap09Fixed {
    public static void main(String[] args) {
        int completed = 75;
        System.out.println(NumberFormat.getPercentInstance(Locale.US).format(completed / 100.0));
    }
}
