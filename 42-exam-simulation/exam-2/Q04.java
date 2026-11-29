// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: B
// expect: output
// > 12 13 03:30 +02:00
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q04 {
    public static void main(String[] args) {
        ZoneId zone = ZoneId.of("Europe/Paris");
        ZonedDateTime before = ZonedDateTime.of(LocalDateTime.of(2024, 3, 30, 12, 0), zone);
        ZonedDateTime gap = ZonedDateTime.of(LocalDateTime.of(2024, 3, 31, 2, 30), zone);
        System.out.println(before.plusDays(1).getHour() + " " + before.plusHours(24).getHour() + " "
                + gap.toLocalTime() + " " + gap.getOffset());
    }
}
