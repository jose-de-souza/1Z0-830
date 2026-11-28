// expect: output
// > -04:00 01:30 -05:00 25 02:30
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q08 {
    public static void main(String[] args) {
        ZonedDateTime start = ZonedDateTime.of(LocalDateTime.of(2026, 11, 1, 1, 30), ZoneId.of("America/New_York"));
        ZonedDateTime later = start.plusHours(1);
        ZonedDateTime nextDay = start.plusDays(1);
        System.out.println(start.getOffset() + " " + later.toLocalTime() + " " + later.getOffset() + " "
                + Duration.between(start, nextDay).toHours() + " " + start.plusHours(2).toLocalTime());
    }
}
