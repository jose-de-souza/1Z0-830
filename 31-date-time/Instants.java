import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.UnsupportedTemporalTypeException;

/** Works with points on the time line, which have no zone and no calendar. */
public class Instants {
    public static void main(String[] args) {
        Instant placed = Instant.parse("2026-03-08T06:30:00Z");
        Instant shipped = placed.plus(Duration.ofHours(5)).plusSeconds(90);
        System.out.println(placed + " " + shipped + " " + Duration.between(placed, shipped) + " "
                + placed.isBefore(shipped) + " " + Instant.EPOCH + " " + Instant.ofEpochSecond(86_400));

        System.out.println(placed.plus(2, ChronoUnit.DAYS) + " " + placed.truncatedTo(ChronoUnit.HOURS) + " "
                + placed.getEpochSecond());
        try {
            placed.plus(1, ChronoUnit.MONTHS);
        } catch (UnsupportedTemporalTypeException problem) {
            System.out.println(problem.getMessage());
        }

        ZonedDateTime inNewYork = placed.atZone(ZoneId.of("America/New_York"));
        ZonedDateTime inTokyo = placed.atZone(ZoneId.of("Asia/Tokyo"));
        System.out.println(inNewYork + " " + inTokyo + " " + inNewYork.toInstant().equals(inTokyo.toInstant()));

        LocalDateTime local = LocalDateTime.of(2026, 3, 8, 6, 30);
        System.out.println(local.toInstant(ZoneOffset.UTC) + " " + local.toInstant(ZoneOffset.ofHours(2)) + " "
                + local.atZone(ZoneId.of("Asia/Tokyo")).toInstant());
    }
}
