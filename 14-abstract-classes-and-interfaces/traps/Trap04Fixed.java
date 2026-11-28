// expect: output
// > insured
public class Trap04Fixed {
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
            return Insured.super.label();
        }
    }

    public static void main(String[] args) {
        System.out.println(new Parcel().label());
    }
}
