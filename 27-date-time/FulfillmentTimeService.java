import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.List;

/** Performs calendar and timeline calculations for fulfillment schedules. */
public final class FulfillmentTimeService {
    public ZonedDateTime localPlacedTime(FulfillmentSchedule schedule) {
        return schedule.placedAt().atZone(schedule.warehouseZone());
    }

    public ZonedDateTime calendarDeadline(ZonedDateTime start, Period period) {
        return start.plus(period);
    }

    public ZonedDateTime elapsedDeadline(ZonedDateTime start, Duration duration) {
        return start.plus(duration);
    }

    public Duration elapsedBetween(ZonedDateTime start, ZonedDateTime end) {
        return Duration.between(start.toInstant(), end.toInstant());
    }

    public Period promisedPeriod(LocalDate start, LocalDate end) {
        return Period.between(start, end);
    }

    public ZonedDateTime resolveLocal(LocalDateTime local, ZoneId zone) {
        return local.atZone(zone);
    }

    public List<ZoneOffset> validOffsets(LocalDateTime local, ZoneId zone) {
        return zone.getRules().getValidOffsets(local);
    }

    public boolean sameInstant(ZonedDateTime first, ZonedDateTime second) {
        return first.toInstant().equals(second.toInstant());
    }

    public long hoursBetween(Instant start, Instant end) {
        return Duration.between(start, end).toHours();
    }
}