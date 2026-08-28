/** Applies inventory reservation rules at one configured warehouse. */
public final class InventoryReservationService {
    private final String warehouseCode;

    public InventoryReservationService(String warehouseCode) {
        this.warehouseCode = warehouseCode;
    }

    public ReservationResult reserve(ReservationRequest request, String warehouseCode) {
        var requestedUnits = request.requestedUnits();
        var availableUnits = request.availableUnits();
        int reservedUnits;
        String status;

        if (requestedUnits <= 0) {
            reservedUnits = 0;
            status = "INVALID_QUANTITY";
        } else if (availableUnits >= requestedUnits) {
            reservedUnits = requestedUnits;
            status = request.priority() ? "PRIORITY_RESERVED" : "RESERVED";
        } else {
            var partialUnits = Math.max(availableUnits, 0);
            reservedUnits = partialUnits;
            status = partialUnits == 0 ? "OUT_OF_STOCK" : "PARTIALLY_RESERVED";
        }

        var auditTrail = "";
        for (var step = 1; step <= 2; step++) {
            var separator = auditTrail.isEmpty() ? "" : " -> ";
            String detail;
            if (step == 1) {
                detail = "requested=" + requestedUnits;
            } else {
                detail = "reserved=" + reservedUnits;
            }
            auditTrail += separator + detail;
        }

        var route = warehouseCode + "->" + this.warehouseCode;
        return new ReservationResult(status, reservedUnits, route + " | " + auditTrail);
    }
}