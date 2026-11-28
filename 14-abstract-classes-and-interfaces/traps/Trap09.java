// expect: output
// > crate
public class Trap09 {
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
    }

    public static void main(String[] args) {
        Tracked tracked = new TrackedCrate();
        System.out.println(tracked.label());
    }
}
