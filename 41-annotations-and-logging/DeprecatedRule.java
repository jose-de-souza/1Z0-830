public class DeprecatedRule {
    @SuppressWarnings("deprecation")
    static int callDeprecated() {
        return Prices.gross(1000);
    }

    @SuppressWarnings("removal")
    static int callForRemoval() {
        return Prices.oldGross(1000);
    }

    public static void main(String[] args) throws NoSuchMethodException {
        System.out.println(callDeprecated() + " " + callForRemoval() + " " + Prices.gross(1000, 7));

        Deprecated plain = Prices.class.getDeclaredMethod("gross", int.class).getAnnotation(Deprecated.class);
        Deprecated removal = Prices.class.getDeclaredMethod("oldGross", int.class).getAnnotation(Deprecated.class);
        System.out.println("since " + plain.since() + ", forRemoval " + plain.forRemoval());
        System.out.println("since " + removal.since() + ", forRemoval " + removal.forRemoval());
        System.out.println(Prices.class.getDeclaredMethod("gross", int.class, int.class)
                .isAnnotationPresent(Deprecated.class));
    }
}

// A class of its own: inside one top-level class, using what it deprecates gives no warning.
class Prices {
    /**
     * @deprecated use {@link #gross(int, int)}, which takes the tax rate.
     */
    @Deprecated(since = "2.0")
    static int gross(int cents) {
        return gross(cents, 20);
    }

    /**
     * @deprecated rounding was wrong; will be removed.
     */
    @Deprecated(since = "1.5", forRemoval = true)
    static int oldGross(int cents) {
        return cents * 12 / 10;
    }

    static int gross(int cents, int percent) {
        return cents + cents * percent / 100;
    }
}
