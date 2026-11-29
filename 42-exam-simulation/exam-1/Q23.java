// objective: Implementing Localization
// key: A, E
// expect: output
// files: Store.properties Store_fr.properties
// > true false false false true
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;

public class Q23 {
    static boolean missing(Locale locale) {
        try {
            ResourceBundle.getBundle("Store", locale);
            return false;
        } catch (MissingResourceException e) {
            return true;
        }
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ResourceBundle bundle = ResourceBundle.getBundle("Store", Locale.CANADA_FRENCH);
        boolean a = bundle.getString("hello").equals("Bonjour");
        boolean b = !bundle.containsKey("tax");
        boolean c = bundle.getLocale().equals(Locale.CANADA_FRENCH);
        boolean d = missing(Locale.GERMANY);
        boolean e = bundle.getString("bye").equals("Bye") && bundle.keySet().size() == 3;
        System.out.println(a + " " + b + " " + c + " " + d + " " + e);
    }
}
