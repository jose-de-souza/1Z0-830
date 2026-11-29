package orders.pricing.internal;

public class Rounding {
    private Rounding() {
    }

    public static int toTen(int cents) {
        return cents / 10 * 10;
    }
}
