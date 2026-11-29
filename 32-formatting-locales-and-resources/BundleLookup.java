import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.TreeSet;

/** Looks up texts in the Labels bundles for several locales. */
public class BundleLookup {
    static String texts(Locale requested) {
        ResourceBundle bundle = ResourceBundle.getBundle("Labels", requested);
        return requested + " -> bundle '" + bundle.getLocale() + "': " + bundle.getString("greeting") + " / "
                + bundle.getString("total") + " / " + bundle.getString("help");
    }

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        System.out.println(texts(Locale.of("fr", "CA")));
        System.out.println(texts(Locale.FRANCE));
        System.out.println(texts(Locale.GERMANY));
        System.out.println(texts(Locale.JAPAN));

        Locale.setDefault(Locale.of("fr", "CA"));
        System.out.println(texts(Locale.JAPAN));
        System.out.println(texts(Locale.GERMANY));
        System.out.println(ResourceBundle.getBundle("Labels").getString("total"));
        Locale.setDefault(Locale.US);

        ResourceBundle french = ResourceBundle.getBundle("Labels", Locale.FRENCH);
        System.out.println(new TreeSet<>(french.keySet()) + " " + french.containsKey("help"));
        try {
            french.getString("missing");
        } catch (MissingResourceException problem) {
            System.out.println("no such key: " + problem.getKey());
        }
        try {
            ResourceBundle.getBundle("Nothing", Locale.FRENCH);
        } catch (MissingResourceException problem) {
            System.out.println("no such bundle: " + problem.getClassName());
        }
    }
}
