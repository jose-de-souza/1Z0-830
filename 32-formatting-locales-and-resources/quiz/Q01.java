// expect: output
// > pt_BR true pt false br_PT pt-BR BRpt
import java.util.Locale;

public class Q01 {
    public static void main(String[] args) {
        Locale a = Locale.of("pt", "BR");
        Locale b = Locale.forLanguageTag("pt-BR");
        Locale c = Locale.of("pt");
        Locale d = Locale.of("BR", "pt");
        System.out.println(a + " " + a.equals(b) + " " + c + " " + c.equals(a) + " " + d + " " + a.toLanguageTag()
                + " " + a.getCountry() + a.getLanguage());
    }
}
