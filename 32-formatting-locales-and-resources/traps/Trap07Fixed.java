// expect: output
// > Hello
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Trap07Fixed {
    public static void main(String[] args) {
        Locale.setDefault(Locale.FRANCE);
        ResourceBundle labels = ResourceBundle.getBundle("Labels", Locale.ROOT);
        System.out.println(labels.getString("greeting"));
    }
}
