import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Immutable timing inputs for one order's fulfillment. */
public record FulfillmentSchedule(String orderId, Instant placedAt,
                                  ZoneId warehouseZone, LocalDate promisedDate) {
}