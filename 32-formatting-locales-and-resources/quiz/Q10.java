// expect: throws java.util.MissingResourceException
// > Hallo Total Hello de
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Q10 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.GERMANY);
        ResourceBundle italian = ResourceBundle.getBundle("Labels", Locale.ITALY);
        ResourceBundle root = ResourceBundle.getBundle("Labels", Locale.ROOT);
        System.out.println(italian.getString("greeting") + " " + italian.getString("total") + " "
                + root.getString("greeting") + " " + italian.getLocale());
        System.out.println(italian.getString("farewell"));
    }
}
