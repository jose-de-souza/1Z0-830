// expect: output
// > KB skip skip
// > 42 -1 5
public class Q07 {
    static String clean(Object value) {
        if (!(value instanceof String text) || text.isBlank()) {
            return "skip";
        }
        return text.strip().toUpperCase();
    }

    static int size(Object value) {
        if (value instanceof Integer number && number > 10) {
            return number;
        }
        return value instanceof String text ? text.length() : -1;
    }

    public static void main(String[] args) {
        System.out.println(clean(" kb ") + " " + clean(42) + " " + clean("  "));
        System.out.println(size(42) + " " + size(7) + " " + size("seven"));
    }
}
