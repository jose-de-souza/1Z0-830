// expect: output
// > 5 true false true
// > 23539
// > 6 false true true
// > 23839
// > 26497
/** Model solution of the practice lab. */
public class CheckoutOptions {
    static final int GIFT_WRAP = 1;
    static final int EXPRESS = 1 << 1;
    static final int INSURED = 1 << 2;

    static int add(int options, int option) {
        return options | option;
    }

    static int remove(int options, int option) {
        return options & ~option;
    }

    static boolean has(int options, int option) {
        return (options & option) != 0;
    }

    static long totalInCents(long unitPriceInCents, int quantity, int discountPercent, int options) {
        long subtotal = unitPriceInCents * quantity;
        long discount = discountPercent > 0 && discountPercent <= 100 ? subtotal * discountPercent / 100 : 0;
        long shipping = has(options, EXPRESS) ? 1_299 : 499;
        long wrapping = has(options, GIFT_WRAP) ? 250L * quantity : 0;
        long insurance = has(options, INSURED) ? (subtotal - discount) / 50 : 0;
        return subtotal - discount + shipping + wrapping + insurance;
    }

    public static void main(String[] args) {
        int options = add(add(0, GIFT_WRAP), INSURED);
        System.out.println(options + " " + has(options, GIFT_WRAP) + " " + has(options, EXPRESS) + " " + has(options, INSURED));
        System.out.println(totalInCents(12_999L, 2, 15, options));

        options = remove(add(options, EXPRESS), GIFT_WRAP);
        System.out.println(options + " " + has(options, GIFT_WRAP) + " " + has(options, EXPRESS) + " " + has(options, INSURED));
        System.out.println(totalInCents(12_999L, 2, 15, options));
        System.out.println(totalInCents(12_999L, 2, 150, 0));
    }
}
