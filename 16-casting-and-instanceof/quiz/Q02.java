// expect: throws java.lang.ClassCastException
// > TRK
public class Q02 {
    static class Event {
        String name() {
            return "event";
        }
    }

    static class Shipment extends Event {
        @Override
        String name() {
            return "shipment";
        }

        String code() {
            return "TRK";
        }
    }

    static class Payment extends Event {
    }

    public static void main(String[] args) {
        Event plain = new Event();
        Event shipped = new Shipment();
        Shipment first = (Shipment) shipped;
        System.out.println(first.code());
        Shipment second = (Shipment) plain;
        System.out.println(second.code());
        System.out.println("done");
    }
}
