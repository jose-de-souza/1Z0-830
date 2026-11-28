/** Shows what a cast does to a reference, and what it cannot do. */
public class Casts {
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
            return "TRK-1";
        }
    }

    static class Payment extends Event {
    }

    public static void main(String[] args) {
        Shipment shipment = new Shipment();
        Event event = shipment;
        Object object = event;
        System.out.println((object == shipment) + " " + event.name());

        Shipment back = (Shipment) object;
        System.out.println(back.code() + " " + ((Shipment) event).code());

        Event nothing = null;
        Shipment stillNothing = (Shipment) nothing;
        System.out.println(stillNothing);

        Event payment = new Payment();
        try {
            Shipment wrong = (Shipment) payment;
            System.out.println(wrong.code());
        } catch (ClassCastException e) {
            System.out.println("ClassCastException: a Payment is not a Shipment");
        }
    }
}
