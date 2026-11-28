// expect: output
// > P-2 P-3 P-1
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Trap07Fixed {
    record Parcel(String id, int weight) {
    }

    public static void main(String[] args) {
        List<Parcel> parcels = new ArrayList<>(List.of(new Parcel("P-1", 10), new Parcel("P-2", 30),
                new Parcel("P-3", 30)));
        parcels.sort(Comparator.comparing(Parcel::weight).reversed().thenComparing(Parcel::id));
        System.out.println(parcels.get(0).id() + " " + parcels.get(1).id() + " " + parcels.get(2).id());
    }
}
