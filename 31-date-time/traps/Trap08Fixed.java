// expect: output
// > 12:00
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Trap08Fixed {
    public static void main(String[] args) {
        ZonedDateTime start = ZonedDateTime.of(LocalDateTime.of(2026, 3, 7, 12, 0), ZoneId.of("America/New_York"));
        System.out.println(start.plusDays(1).toLocalTime());
    }
}
