// expect: output
// > [] false [9] true false
public class Q04 {
    static class Rates {
        @Deprecated
        static int vat() {
            return 19;
        }

        @Deprecated(since = "9", forRemoval = true)
        static int oldVat() {
            return 16;
        }

        static int reduced() {
            return 7;
        }
    }

    public static void main(String[] args) throws NoSuchMethodException {
        Deprecated plain = Rates.class.getDeclaredMethod("vat").getAnnotation(Deprecated.class);
        Deprecated removal = Rates.class.getDeclaredMethod("oldVat").getAnnotation(Deprecated.class);
        Deprecated none = Rates.class.getDeclaredMethod("reduced").getAnnotation(Deprecated.class);
        System.out.println("[" + plain.since() + "] " + plain.forRemoval() + " [" + removal.since() + "] "
                + removal.forRemoval() + " " + (none != null));
    }
}
