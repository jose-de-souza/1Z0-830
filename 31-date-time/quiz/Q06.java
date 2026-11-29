// expect: output
// > UnsupportedTemporalTypeException UnsupportedTemporalTypeException DateTimeException 2026-01-02T06:00 DateTimeParseException 2026-01-08
import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;

public class Q06 {
    public static void main(String[] args) {
        for (int attempt = 1; attempt <= 6; attempt++) {
            try {
                Object result = switch (attempt) {
                    case 1 -> LocalDate.of(2026, 1, 1).plus(Duration.ofDays(1));
                    case 2 -> LocalTime.of(10, 0).plus(Period.ofDays(1));
                    case 3 -> LocalDate.of(2025, 2, 29);
                    case 4 -> LocalDateTime.of(2026, 1, 1, 10, 0).plus(Duration.ofHours(20));
                    case 5 -> LocalDate.parse("2026-3-5");
                    default -> LocalDate.of(2026, 1, 1).plus(Period.ofWeeks(1));
                };
                System.out.print(result + " ");
            } catch (DateTimeException problem) {
                System.out.print(problem.getClass().getSimpleName() + " ");
            }
        }
        System.out.println();
    }
}
