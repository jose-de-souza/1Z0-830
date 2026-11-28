import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

/** Gives a class a natural order by implementing Comparable. */
public class NaturalOrder {
    record Parcel(String id, int weight) implements Comparable<Parcel> {
        @Override
        public int compareTo(Parcel other) {
            return Integer.compare(weight, other.weight);
        }
    }

    record Label(String text) {
    }

    public static void main(String[] args) {
        System.out.println("a".compareTo("b") + " " + "b".compareTo("a") + " " + "a".compareTo("a") + " "
                + Integer.valueOf(5).compareTo(9) + " " + Integer.compare(9, 5) + " " + "apple".compareTo("apply"));

        Parcel heavy = new Parcel("P-1", 30);
        Parcel light = new Parcel("P-2", 10);
        Parcel medium = new Parcel("P-3", 20);
        System.out.println(heavy.compareTo(light) + " " + light.compareTo(heavy) + " "
                + medium.compareTo(new Parcel("P-9", 20)));

        List<Parcel> parcels = new ArrayList<>(List.of(heavy, light, medium));
        Collections.sort(parcels);
        System.out.println(parcels.get(0).id() + " " + parcels.get(1).id() + " " + parcels.get(2).id() + " "
                + Collections.max(parcels).id() + " " + new TreeSet<>(parcels).first().id());

        try {
            new TreeSet<Label>().add(new Label("fragile"));
        } catch (ClassCastException problem) {
            System.out.println("a Label cannot be compared");
        }
    }
}
