// expect: does not compile
// message: Trackable c = (Trackable) note;
// message: Integer d = (Integer) text;
// message: Event g = (Event) text;
// message: 3 errors
public class Q03 {
    interface Trackable {
    }

    static class Event {
    }

    static final class Note {
    }

    static class Shipment extends Event implements Trackable {
    }

    public static void main(String[] args) {
        Event event = new Shipment();
        String text = "x";
        Note note = new Note();
        Integer number = 5;
        Object object = text;

        Trackable a = (Trackable) event;
        Shipment b = (Shipment) event;
        Trackable c = (Trackable) note;
        Integer d = (Integer) text;
        Number e = (Number) number;
        String f = (String) object;
        Event g = (Event) text;
        System.out.println("" + a + b + c + d + e + f + g);
    }
}
