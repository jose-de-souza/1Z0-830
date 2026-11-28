/** Shows what a method may return and how the value is converted. */
public class ReturnValues {
    public static void main(String[] args) {
        System.out.println(units(3) + " " + cents(3) + " " + weight(3));
        System.out.println(band(0) + " " + band(5) + " " + band(50));
        log("done");
    }

    static int units(int boxes) {
        return boxes * 4;
    }

    static long cents(int units) {
        return units * 250;
    }

    static double weight(int units) {
        return units;
    }

    static String band(int stock) {
        if (stock <= 0) {
            return "none";
        }
        if (stock < 10) {
            return "low";
        }
        return "ok";
    }

    static void log(String message) {
        if (message.isBlank()) {
            return;
        }
        System.out.println("log: " + message);
    }
}
