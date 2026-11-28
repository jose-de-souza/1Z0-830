// expect: output
// > fr_CA French
import java.util.Locale;

public class Trap01Fixed {
    public static void main(String[] args) {
        Locale locale = Locale.of("fr", "CA");
        System.out.println(locale + " " + locale.getDisplayLanguage(Locale.ENGLISH));
    }
}
