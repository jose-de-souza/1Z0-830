// expect: does not compile
// message: class Parcel inherits unrelated defaults for label() from types Tracked and Insured
public class Trap04 {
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
    }

    public static void main(String[] args) {
        System.out.println(new Parcel().label());
    }
}
