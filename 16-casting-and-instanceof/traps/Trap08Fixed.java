// expect: output
// > event
public class Trap08Fixed {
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
        System.out.println(plain.name());
    }
}
