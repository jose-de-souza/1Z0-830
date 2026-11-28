/** Shows where a final field may receive its one value. */
public class FinalFields {
    static class Tariff {
        static final int STANDARD_CENTS = 499;
        static final int EXPRESS_CENTS;

        static {
            EXPRESS_CENTS = STANDARD_CENTS * 2 + 301;
        }

        final String zone;
        final int surcharge = 50;
        final int total;

        {
            total = STANDARD_CENTS + surcharge;
        }

        Tariff(String zone) {
            this.zone = zone;
        }
    }

    public static void main(String[] args) {
        Tariff tariff = new Tariff("EU");
        System.out.println(Tariff.STANDARD_CENTS + " " + Tariff.EXPRESS_CENTS);
        System.out.println(tariff.zone + " " + tariff.surcharge + " " + tariff.total);
    }
}
