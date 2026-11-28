// expect: output
// > 03:00 -04:00 01:00 23 02:00
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q07 {
    public static void main(String[] args) {
        ZonedDateTime start = ZonedDateTime.of(LocalDateTime.of(2026, 3, 8, 1, 0), ZoneId.of("America/New_York"));
        ZonedDateTime oneHour = start.plusHours(1);
        ZonedDateTime oneDay = start.plusDays(1);
        System.out.println(oneHour.toLocalTime() + " " + oneHour.getOffset() + " " + oneDay.toLocalTime() + " "
                + Duration.between(start, oneDay).toHours() + " " + start.plusHours(24).toLocalTime());
    }
}
