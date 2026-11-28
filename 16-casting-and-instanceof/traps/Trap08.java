// expect: output
// > shipment
public class Trap08 {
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
        Shipment shipment = new Shipment();
        System.out.println(((Event) shipment).name());
    }
}
