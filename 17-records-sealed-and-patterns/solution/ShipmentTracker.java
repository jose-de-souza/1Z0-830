// expect: output
// > ORD-1 is packed
// > ORD-2 arrives today from Lyon, FR
// > ORD-3 is in Porto, PT with 50 hours left
// > ORD-4 was signed for by Ada
// > no shipment
// > true
/** Model solution of the practice lab. */
public class ShipmentTracker {
    record Location(String city, String country) {
        Location {
            if (city == null || city.isBlank() || country == null || country.isBlank()) {
                throw new IllegalArgumentException("city and country are required");
            }
            country = country.toUpperCase();
        }
    }

    sealed interface Shipment permits Packed, InTransit, Delivered {
    }

    record Packed(String orderId) implements Shipment {
    }

    record InTransit(String orderId, Location location, int hoursLeft) implements Shipment {
        InTransit {
            if (hoursLeft < 0) {
                throw new IllegalArgumentException("hours left must not be negative");
            }
        }
    }

    record Delivered(String orderId, String signedBy) implements Shipment {
    }

    static String describe(Shipment shipment) {
        return switch (shipment) {
            case null -> "no shipment";
            case Packed(String orderId) -> orderId + " is packed";
            case InTransit(String orderId, Location(String city, String country), int hoursLeft)
                    when hoursLeft <= 24 -> orderId + " arrives today from " + city + ", " + country;
            case InTransit(String orderId, Location(String city, String country), int hoursLeft) ->
                    orderId + " is in " + city + ", " + country + " with " + hoursLeft + " hours left";
            case Delivered(String orderId, String signedBy) -> orderId + " was signed for by " + signedBy;
        };
    }

    public static void main(String[] args) {
        System.out.println(describe(new Packed("ORD-1")));
        System.out.println(describe(new InTransit("ORD-2", new Location("Lyon", "fr"), 6)));
        System.out.println(describe(new InTransit("ORD-3", new Location("Porto", "pt"), 50)));
        System.out.println(describe(new Delivered("ORD-4", "Ada")));
        System.out.println(describe(null));
        System.out.println(new Location("Lyon", "fr").equals(new Location("Lyon", "FR")));
    }
}
