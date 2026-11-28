// expect: output
// > tracked+insured base base
public class Q03 {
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
        public String label() {
            return Tracked.super.label() + "+" + Insured.super.label();
        }
    }

    static class Base {
        public String label() {
            return "base";
        }
    }

    static class Crate extends Base implements Tracked {
    }

    public static void main(String[] args) {
        Tracked tracked = new Crate();
        System.out.println(new Parcel().label() + " " + new Crate().label() + " " + tracked.label());
    }
}
