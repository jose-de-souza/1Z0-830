/** Shows which method wins when a default method has competition. */
public class DefaultConflicts {
    interface Tracked {
        default String label() {
            return "tracked";
        }
    }

    interface Insured {
        default String label() {
            return "insured";
        }
    }

    static class Parcel implements Tracked, Insured {
        @Override
        public String label() {
            return Tracked.super.label() + " and " + Insured.super.label();
        }
    }

    static class Crate {
        public String label() {
            return "crate";
        }
    }

    static class TrackedCrate extends Crate implements Tracked {
    }

    public static void main(String[] args) {
        System.out.println(new Parcel().label());

        Tracked tracked = new TrackedCrate();
        System.out.println(tracked.label());
    }
}
