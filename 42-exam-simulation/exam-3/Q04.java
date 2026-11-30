// objective: Implementing Localization
// key: E
// expect: output
// files: Shop.properties Shop_de.properties
// > Laden Open de Shop
import java.util.Locale;
import java.util.ResourceBundle;

public class Q04 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.GERMANY);
        ResourceBundle bundle = ResourceBundle.getBundle("Shop", Locale.FRANCE);
        ResourceBundle root = ResourceBundle.getBundle("Shop", Locale.ROOT);
        System.out.println(bundle.getString("title") + " " + bundle.getString("open") + " " + bundle.getLocale() + " "
                + root.getString("title"));
    }
}
