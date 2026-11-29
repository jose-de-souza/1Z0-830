// expect: output
// > 7,500%
import java.text.NumberFormat;
import java.util.Locale;

public class Trap09 {
    public static void main(String[] args) {
        int completed = 75;
        System.out.println(NumberFormat.getPercentInstance(Locale.US).format(completed));
    }
}
