/** Shows what an enum is: a class with a fixed list of objects. */
public class Enums {
    enum Zone {
        LOCAL("L", 1), DOMESTIC("D", 3), ABROAD("A", 7);

        private final String code;
        private final int days;

        Zone(String code, int days) {
            this.code = code;
            this.days = days;
            System.out.println("creating " + this);
        }

        String code() {
            return code;
        }

        boolean slow() {
            return days > 2;
        }
    }

    enum Fee {
        FLAT {
            @Override
            long cents(int kilograms) {
                return 499;
            }
        },
        BY_WEIGHT {
            @Override
            long cents(int kilograms) {
                return 150L * kilograms;
            }
        };

        abstract long cents(int kilograms);
    }

    public static void main(String[] args) {
        System.out.println("main starts");
        Zone zone = Zone.valueOf("DOMESTIC");
        System.out.println(zone + " " + zone.name() + " " + zone.ordinal() + " " + zone.code() + " " + zone.slow());
        System.out.println(Zone.values().length + " " + (zone == Zone.DOMESTIC) + " " + zone.compareTo(Zone.ABROAD));

        String text = switch (zone) {
            case LOCAL -> "today";
            case DOMESTIC -> "this week";
            case ABROAD -> "next week";
        };
        System.out.println(text);

        for (Fee fee : Fee.values()) {
            System.out.println(fee + " " + fee.cents(4));
        }
    }
}
