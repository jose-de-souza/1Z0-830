// expect: throws java.lang.NullPointerException
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Trap06 {
    record Parcel(String id, String zone) {
    }

    public static void main(String[] args) {
        List<Parcel> parcels = new ArrayList<>(List.of(new Parcel("P-1", "B"), new Parcel("P-2", null),
                new Parcel("P-3", "A")));
        parcels.sort(Comparator.comparing(Parcel::zone));
        System.out.println(parcels.get(0).id());
    }
}
