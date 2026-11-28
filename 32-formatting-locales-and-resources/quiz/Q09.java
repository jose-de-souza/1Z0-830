// expect: output
// > Total (fr_CA) | Bonjour | Help desk | Total (fr) | Hallo | Total
// files: Labels.properties Labels_fr.properties Labels_fr_CA.properties Labels_de.properties
import java.util.Locale;
import java.util.ResourceBundle;

public class Q09 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        ResourceBundle canada = ResourceBundle.getBundle("Labels", Locale.of("fr", "CA"));
        ResourceBundle belgium = ResourceBundle.getBundle("Labels", Locale.of("fr", "BE"));
        ResourceBundle austria = ResourceBundle.getBundle("Labels", Locale.of("de", "AT"));
        System.out.println(canada.getString("total") + " | " + canada.getString("greeting") + " | "
                + canada.getString("help") + " | " + belgium.getString("total") + " | " + austria.getString("greeting")
                + " | " + austria.getString("total"));
    }
}
