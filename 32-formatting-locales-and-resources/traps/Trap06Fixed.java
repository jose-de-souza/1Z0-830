// expect: output
// > Bonjour
// > (no text)
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Trap06Fixed {
    public static void main(String[] args) {
        ResourceBundle labels = ResourceBundle.getBundle("Labels", Locale.FRANCE);
        System.out.println(labels.getString("greeting"));
        System.out.println(labels.containsKey("goodbye") ? labels.getString("goodbye") : "(no text)");
    }
}
