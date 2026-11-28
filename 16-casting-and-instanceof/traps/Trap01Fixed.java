// expect: output
// > not a shipment
public class Trap01Fixed {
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
        Event event = new Payment();
        if (event instanceof Shipment shipment) {
            System.out.println(shipment.code());
        } else {
            System.out.println("not a shipment");
        }
    }
}
