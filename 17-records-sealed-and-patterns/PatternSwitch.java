/** Shows guards, case order, null handling and default in a pattern switch. */
public class PatternSwitch {
    sealed interface Shipment permits Parcel, Letter {
    }

    record Parcel(String id, double kilograms) implements Shipment {
    }

    record Letter(String id, boolean registered) implements Shipment {
    }

    static String route(Shipment shipment) {
        return switch (shipment) {
            case null -> "nothing to route";
            case Parcel(String id, double kilograms) when kilograms > 30 -> id + ": freight";
            case Parcel(String id, double kilograms) -> id + ": van";
            case Letter(String id, boolean registered) when registered -> id + ": courier";
            case Letter letter -> letter.id() + ": post";
        };
    }

    static String size(Object value) {
        return switch (value) {
            case Integer number when number > 100 -> "large number";
            case Integer number -> "number";
            case String text -> "text of " + text.length();
            case null, default -> "something else";
        };
    }

    public static void main(String[] args) {
        System.out.println(route(new Parcel("P-1", 42.0)));
        System.out.println(route(new Parcel("P-2", 3.5)));
        System.out.println(route(new Letter("L-1", true)));
        System.out.println(route(new Letter("L-2", false)));
        System.out.println(route(null));
        System.out.println(size(500) + ", " + size(5) + ", " + size("keyboard") + ", " + size(2.5) + ", " + size(null));
    }
}
