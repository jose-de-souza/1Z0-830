// objective: Implementing Localization
// key: E
// expect: output
// > fr_CA pt-BR DE KB has 3 items 09/03/25
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class Q05 {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Locale canada = Locale.of("fr", "CA");
        Locale brazil = new Locale.Builder().setLanguage("pt").setRegion("BR").build();
        String message = MessageFormat.format("{1} has {0} items", 3, "KB");
        String date = DateTimeFormatter.ofPattern("dd/MM/yy").format(LocalDate.of(2025, 3, 9));
        System.out.println(canada + " " + brazil.toLanguageTag() + " " + Locale.forLanguageTag("de-DE").getCountry() + " "
                + message + " " + date);
    }
}
