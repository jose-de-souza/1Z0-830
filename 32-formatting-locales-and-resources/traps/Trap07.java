// expect: output
// > Bonjour
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Trap07 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.FRANCE);
        ResourceBundle labels = ResourceBundle.getBundle("Labels", Locale.ENGLISH);
        System.out.println(labels.getString("greeting"));
    }
}
