// expect: throws java.lang.ClassCastException
public class Trap01 {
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
        Shipment shipment = (Shipment) event;
        System.out.println(shipment.code());
    }
}
