// expect: output
// > ca_FR Catalan
import java.util.Locale;

public class Trap01 {
    public static void main(String[] args) {
        Locale locale = Locale.of("CA", "fr");
        System.out.println(locale + " " + locale.getDisplayLanguage(Locale.ENGLISH));
    }
}
