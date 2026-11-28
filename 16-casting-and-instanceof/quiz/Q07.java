// expect: does not compile
// message: String second = (Shipment) event.code();
// message: cannot find symbol
public class Q07 {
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
        Event event = new Shipment();
        String first = ((Shipment) event).code();
        String second = (Shipment) event.code();
        System.out.println(first + second);
    }
}
