// expect: throws java.util.MissingResourceException
// > Bonjour
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Trap06 {
    public static void main(String[] args) {
        ResourceBundle labels = ResourceBundle.getBundle("Labels", Locale.FRANCE);
        System.out.println(labels.getString("greeting"));
        System.out.println(labels.getString("goodbye"));
    }
}
