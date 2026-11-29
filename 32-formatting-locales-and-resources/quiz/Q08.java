// expect: output
// > b-a-b 3 of {1} {0} is x 12,345 12345
import java.text.MessageFormat;
import java.util.Locale;

public class Q08 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.out.println(MessageFormat.format("{1}-{0}-{1}", "a", "b") + " "
                + MessageFormat.format("{0} of {1}", 3) + " " + MessageFormat.format("'{0}' is {0}", "x") + " "
                + MessageFormat.format("{0}", 12345) + " " + MessageFormat.format("{0,number,#}", 12345));
    }
}
