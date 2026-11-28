import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/** Attaches time zones to local date-times and converts between zones. */
public class ZonedTimes {
    public static void main(String[] args) {
        ZoneId paris = ZoneId.of("Europe/Paris");
        ZoneId tokyo = ZoneId.of("Asia/Tokyo");
        LocalDateTime local = LocalDateTime.of(2026, 6, 15, 12, 0);

        ZonedDateTime inParis = ZonedDateTime.of(local, paris);
        ZonedDateTime alsoParis = local.atZone(paris);
        ZonedDateTime fromParts = ZonedDateTime.of(LocalDate.of(2026, 6, 15), LocalTime.NOON, paris);
        System.out.println(inParis + " " + inParis.equals(alsoParis) + " " + inParis.equals(fromParts));

        ZonedDateTime sameInstant = inParis.withZoneSameInstant(tokyo);
        ZonedDateTime sameLocal = inParis.withZoneSameLocal(tokyo);
        System.out.println(sameInstant + " " + sameLocal);
        System.out.println(inParis.toInstant() + " " + sameInstant.toInstant() + " " + sameLocal.toInstant());
        System.out.println(inParis.equals(sameInstant) + " " + inParis.isEqual(sameInstant) + " "
                + inParis.isEqual(sameLocal) + " " + inParis.isAfter(sameLocal));

        System.out.println(inParis.getZone() + " " + inParis.getOffset() + " " + inParis.toLocalDateTime() + " "
                + inParis.toLocalDate() + " " + inParis.getHour());

        OffsetDateTime withOffset = OffsetDateTime.of(local, ZoneOffset.ofHours(-5));
        ZonedDateTime fixedOffset = ZonedDateTime.of(local, ZoneOffset.UTC);
        System.out.println(withOffset + " " + fixedOffset + " " + withOffset.toInstant());
    }
}
