// expect: does not compile
// message: cannot find symbol
// message: method code()
public class Trap02 {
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
        String code = (Shipment) event.code();
        System.out.println(code);
    }
}
