// expect: output
// > tracked crate
public class Trap09Fixed {
    interface Tracked {
        default String label() {
            return "tracked";
        }
    }

    static class Crate {
        public String label() {
            return "crate";
        }
    }

    static class TrackedCrate extends Crate implements Tracked {
        @Override
        public String label() {
            return Tracked.super.label() + " " + super.label();
        }
    }

    public static void main(String[] args) {
        Tracked tracked = new TrackedCrate();
        System.out.println(tracked.label());
    }
}
