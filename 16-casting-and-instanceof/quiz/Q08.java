// expect: throws java.lang.ClassCastException
// > TRK plain null
public class Q08 {
    interface Trackable {
        String code();
    }

    static class Event {
    }

    static class Shipment extends Event implements Trackable {
        public String code() {
            return "TRK";
        }
    }

    static class Refund extends Event {
    }

    public static void main(String[] args) {
        Event[] events = {new Shipment(), new Refund(), null};
        for (Event event : events) {
            if (event instanceof Trackable trackable) {
                System.out.print(trackable.code() + " ");
            } else {
                System.out.print((event == null ? "null" : "plain") + " ");
            }
        }
        System.out.println();
        Trackable forced = (Trackable) events[1];
        System.out.println(forced.code());
    }
}
