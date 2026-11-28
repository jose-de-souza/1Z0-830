// expect: output
// > 21:00 12:00 false true true 2026-01-15T12:00:00Z true
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

public class Q10 {
    public static void main(String[] args) {
        ZonedDateTime london = ZonedDateTime.of(LocalDateTime.of(2026, 1, 15, 12, 0), ZoneId.of("Europe/London"));
        ZonedDateTime tokyo = london.withZoneSameInstant(ZoneId.of("Asia/Tokyo"));
        ZonedDateTime tokyoLocal = london.withZoneSameLocal(ZoneId.of("Asia/Tokyo"));
        Instant instant = london.toInstant();
        System.out.println(tokyo.toLocalTime() + " " + tokyoLocal.toLocalTime() + " " + london.equals(tokyo) + " "
                + london.isEqual(tokyo) + " " + tokyoLocal.isBefore(london) + " " + instant + " "
                + instant.equals(tokyo.toInstant()));
    }
}
