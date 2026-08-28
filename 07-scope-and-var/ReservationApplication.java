/** Runs one inventory reservation through a configured warehouse. */
public class ReservationApplication {
    public static void main(String[] arguments) {
        var service = new InventoryReservationService("WH-EAST");
        var request = new ReservationRequest("ORD-104", "KB-21", 5, 3, true);
        var result = service.reserve(request, "WEB");

        System.out.println("Status: " + result.status());
        System.out.println("Reserved units: " + result.reservedUnits());
        System.out.println("Audit: " + result.auditTrail());
    }
}