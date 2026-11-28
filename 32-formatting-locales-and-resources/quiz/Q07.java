// expect: output
// > 1:fails 2:fails 3:2026 14 4:fails 5:2026-06-05 6:fails
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public class Q07 {
    public static void main(String[] args) {
        LocalDate date = LocalDate.of(2026, 6, 5);
        LocalTime time = LocalTime.of(14, 7);
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> date.format(DateTimeFormatter.ofPattern("HH:mm"));
                    case 2 -> time.format(DateTimeFormatter.ofPattern("yyyy"));
                    case 3 -> LocalDateTime.of(date, time).format(DateTimeFormatter.ofPattern("yyyy HH"));
                    case 4 -> LocalDate.parse("05/06/2026");
                    case 5 -> LocalDate.parse("05/06/2026", DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    default -> time.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(Locale.US));
                };
                System.out.print(attempt + ":" + result + " ");
            } catch (DateTimeException problem) {
                System.out.print(attempt + ":fails ");
            }
        }
        System.out.println();
    }
}
