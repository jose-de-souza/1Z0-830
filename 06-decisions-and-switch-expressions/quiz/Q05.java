// expect: throws java.lang.NullPointerException
// > 13
public class Q05 {
    enum Zone { LOCAL, DOMESTIC, INTERNATIONAL }

    static int days(Zone zone) {
        return switch (zone) {
            case LOCAL -> 1;
            case DOMESTIC, INTERNATIONAL -> {
                int base = zone == Zone.DOMESTIC ? 3 : 7;
                yield base + 1;
            }
        };
    }

    public static void main(String[] args) {
        System.out.println(days(Zone.LOCAL) + days(Zone.DOMESTIC) + days(Zone.INTERNATIONAL));
        System.out.println(days(null));
        System.out.println("done");
    }
}
