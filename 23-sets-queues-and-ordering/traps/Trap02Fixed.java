// expect: output
// > 3
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class Trap02Fixed {
    record Parcel(String id, int weight) {
    }

    public static void main(String[] args) {
        Set<Parcel> parcels = new TreeSet<>(Comparator.comparingInt(Parcel::weight).thenComparing(Parcel::id));
        parcels.addAll(List.of(new Parcel("P-1", 10), new Parcel("P-2", 10), new Parcel("P-3", 20)));
        System.out.println(parcels.size());
    }
}
