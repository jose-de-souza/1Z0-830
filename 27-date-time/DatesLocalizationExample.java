import java.text.NumberFormat;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Locale;

/** Derives a calendar period and formats a number with an explicit locale. */
public class DatesLocalizationExample {
    /*
     * Execution and data-flow notes:
     * Read this example from main downward. Before each statement, identify the
     * current values; after it, identify which value changed, was returned, or
    * was sent to another method.
     */
    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2026, 1, 1);
        // plusMonths creates a new date; between consumes both dates into a period.
        Period period = Period.between(start, start.plusMonths(3));
        Instant instant = Instant.parse("2026-03-29T00:30:00Z");
        ZonedDateTime paris = instant.atZone(ZoneId.of("Europe/Paris"));
        ZonedDateTime nextDay = paris.plusDays(1);
        Duration elapsed = Duration.between(paris.toInstant(), nextDay.toInstant());
        ZonedDateTime resolvedGap = LocalDateTime.of(2026, 3, 29, 2, 30)
            .atZone(ZoneId.of("Europe/Paris"));
        NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.US);
        System.out.println(period + " " + currency.format(12.5));
        System.out.println(paris + " -> " + nextDay + " = " + elapsed.toHours() + " hours");
        System.out.println("gap resolves to " + resolvedGap);
    }
}