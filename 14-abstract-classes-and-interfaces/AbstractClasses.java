/** Shows a class that is finished only by its subclasses. */
public class AbstractClasses {
    abstract static class Fee {
        private final String label;

        Fee(String label) {
            this.label = label;
        }

        abstract long cents();

        String describe() {
            return label + ": " + cents() + " cents";
        }
    }

    static class FlatFee extends Fee {
        FlatFee() {
            super("flat");
        }

        @Override
        long cents() {
            return 499;
        }
    }

    static class WeightFee extends Fee {
        private final int kilograms;

        WeightFee(int kilograms) {
            super("by weight");
            this.kilograms = kilograms;
        }

        @Override
        long cents() {
            return 150L * kilograms;
        }
    }

    public static void main(String[] args) {
        Fee flat = new FlatFee();
        Fee heavy = new WeightFee(4);
        System.out.println(flat.describe());
        System.out.println(heavy.describe());
    }
}
