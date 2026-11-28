// expect: output
// > true true false true false shipment TRK
public class Q01 {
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
        Object o = new Shipment();
        Event e = (Event) o;
        System.out.println((o instanceof Event) + " " + (o instanceof Shipment) + " " + (o instanceof Payment)
                + " " + (e instanceof Object) + " " + (null instanceof Event) + " " + e.name()
                + " " + ((Shipment) e).code());
    }
}
