/** Reports the outcome and audit text produced by a reservation attempt. */
public record ReservationResult(
        String status,
        int reservedUnits,
        String auditTrail) {
}