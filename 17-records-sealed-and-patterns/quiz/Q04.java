// expect: output
// > van bike post freight
public class Q04 {
    sealed interface Shipment permits Parcel, Letter {
    }

    record Parcel(String id, int kilograms) implements Shipment {
    }

    record Letter(String id, boolean registered) implements Shipment {
    }

    static String route(Shipment shipment) {
        return switch (shipment) {
            case Parcel parcel when parcel.kilograms() > 30 -> "freight";
            case Parcel(String id, int kilograms) when kilograms > 5 -> "van";
            case Parcel parcel -> "bike";
            case Letter(var id, var registered) when registered -> "courier";
            case Letter letter -> "post";
        };
    }

    public static void main(String[] args) {
        System.out.println(route(new Parcel("P1", 30)) + " " + route(new Parcel("P2", 5))
                + " " + route(new Letter("L1", false)) + " " + route(new Parcel("P3", 31)));
    }
}
