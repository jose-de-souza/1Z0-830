/** Shows instanceof as a question, and instanceof with a pattern. */
public class InstanceofChecks {
    interface Trackable {
        String code();
    }

    static class Event {
    }

    static class Shipment extends Event implements Trackable {
        @Override
        public String code() {
            return "TRK-1";
        }
    }

    static class Payment extends Event {
    }

    public static void main(String[] args) {
        Event shipment = new Shipment();
        Event payment = new Payment();
        Event nothing = null;

        System.out.println((shipment instanceof Shipment) + " " + (shipment instanceof Event)
                + " " + (shipment instanceof Object) + " " + (shipment instanceof Trackable));
        System.out.println((payment instanceof Shipment) + " " + (payment instanceof Trackable)
                + " " + (nothing instanceof Event));

        System.out.println(describe(shipment) + ", " + describe(payment) + ", " + describe("text") + ", " + describe(null));
    }

    static String describe(Object candidate) {
        if (!(candidate instanceof Event event)) {
            return "not an event";
        }
        if (event instanceof Trackable trackable && !trackable.code().isBlank()) {
            return "tracked " + trackable.code();
        }
        return "plain event";
    }
}
