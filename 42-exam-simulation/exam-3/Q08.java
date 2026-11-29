// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: D
// expect: output
// > 2025-02-28 SATURDAY 2026 2025-02-02T01:00 true
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Q08 {
    public static void main(String[] args) {
        LocalDate end = LocalDate.of(2025, 1, 31).plusMonths(1);
        LocalDate first = end.withDayOfMonth(1);
        LocalDate parsed = LocalDate.parse("2025-12-31").plusDays(1);
        LocalDateTime time = LocalDateTime.of(first, LocalTime.of(23, 0)).plusHours(2);
        System.out.println(end + " " + first.getDayOfWeek() + " " + parsed.getYear() + " " + time + " "
                + LocalDate.of(2024, 1, 1).isLeapYear());
    }
}
