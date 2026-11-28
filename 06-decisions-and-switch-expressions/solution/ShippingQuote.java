// expect: output
// > EMPTY_ORDER ADDRESS_REVIEW APPROVED
// > 499 0 449 899 2499 0
// > 1 2 3
/** Model solution of the practice lab. */
public class ShippingQuote {
    enum Zone { LOCAL, DOMESTIC, INTERNATIONAL }

    static String decision(int items, boolean addressVerified) {
        if (items <= 0) {
            return "EMPTY_ORDER";
        } else if (!addressVerified) {
            return "ADDRESS_REVIEW";
        } else {
            return "APPROVED";
        }
    }

    static long feeInCents(Zone zone, long subtotalInCents, boolean premium) {
        return switch (zone) {
            case null -> 0;
            case LOCAL -> subtotalInCents >= 10_000 ? 0 : 499;
            case DOMESTIC -> {
                long fee = 899;
                yield premium ? fee / 2 : fee;
            }
            case INTERNATIONAL -> 2_499;
        };
    }

    @SuppressWarnings("fallthrough")
    static int checks(Zone zone) {
        int checks = 0;
        switch (zone) {
            case INTERNATIONAL:
                checks++;
            case DOMESTIC:
                checks++;
            case LOCAL:
                checks++;
        }
        return checks;
    }

    public static void main(String[] args) {
        System.out.println(decision(0, true) + " " + decision(2, false) + " " + decision(2, true));
        System.out.println(feeInCents(Zone.LOCAL, 9_999, false) + " " + feeInCents(Zone.LOCAL, 10_000, false)
                + " " + feeInCents(Zone.DOMESTIC, 500, true) + " " + feeInCents(Zone.DOMESTIC, 500, false)
                + " " + feeInCents(Zone.INTERNATIONAL, 500, true) + " " + feeInCents(null, 500, true));
        System.out.println(checks(Zone.LOCAL) + " " + checks(Zone.DOMESTIC) + " " + checks(Zone.INTERNATIONAL));
    }
}
