// expect: output
// > O-1 shipped as TRK-9
// > O-2 paid 7500
// > O-3 large payment
// > O-4 event
// > ignored String
// > ignored null
// > 32500
// > TRK-9
/** Model solution of the practice lab. */
public class EventInbox {
    interface Trackable {
        String code();
    }

    static class Event {
        private final String orderId;

        Event(String orderId) {
            this.orderId = orderId;
        }

        String orderId() {
            return orderId;
        }
    }

    static final class Shipment extends Event implements Trackable {
        private final String code;

        Shipment(String orderId, String code) {
            super(orderId);
            this.code = code;
        }

        @Override
        public String code() {
            return code;
        }
    }

    static final class Payment extends Event {
        private final long cents;

        Payment(String orderId, long cents) {
            super(orderId);
            this.cents = cents;
        }

        long cents() {
            return cents;
        }
    }

    static String describe(Object candidate) {
        if (!(candidate instanceof Event event)) {
            return "ignored " + (candidate == null ? "null" : candidate.getClass().getSimpleName());
        }
        if (event instanceof Trackable trackable) {
            return event.orderId() + " shipped as " + trackable.code();
        }
        if (event instanceof Payment payment && payment.cents() >= 10_000) {
            return event.orderId() + " large payment";
        }
        if (event instanceof Payment payment) {
            return event.orderId() + " paid " + payment.cents();
        }
        return event.orderId() + " event";
    }

    static long totalCents(Object[] inbox) {
        long total = 0;
        for (Object item : inbox) {
            if (item instanceof Payment payment) {
                total += payment.cents();
            }
        }
        return total;
    }

    public static void main(String[] args) {
        Object[] inbox = {
            new Shipment("O-1", "TRK-9"),
            new Payment("O-2", 7_500),
            new Payment("O-3", 25_000),
            new Event("O-4"),
            "note",
            null
        };
        for (Object item : inbox) {
            System.out.println(describe(item));
        }
        System.out.println(totalCents(inbox));

        Event first = (Event) inbox[0];
        System.out.println(((Shipment) first).code());
    }
}
