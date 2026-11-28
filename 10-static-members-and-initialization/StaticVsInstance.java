/** Shows one static field shared by all objects next to one instance field per object. */
public class StaticVsInstance {
    static class Parcel {
        static int created;
        final int number;

        Parcel() {
            created++;
            number = created;
        }

        String label() {
            return "parcel " + number + " of " + created;
        }

        static String summary() {
            return created + " parcels";
        }
    }

    @SuppressWarnings("static")
    public static void main(String[] args) {
        Parcel first = new Parcel();
        Parcel second = new Parcel();
        Parcel third = new Parcel();

        System.out.println(first.label() + ", " + second.label() + ", " + third.label());
        System.out.println(Parcel.created + " " + Parcel.summary());

        Parcel none = null;
        System.out.println(none.created + " " + none.summary());
    }
}
