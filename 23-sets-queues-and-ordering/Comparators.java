import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Sorts the same objects in several orders, each given by a Comparator. */
public class Comparators {
    record Parcel(String id, int weight, String zone) {
    }

    static String ids(List<Parcel> parcels) {
        StringBuilder text = new StringBuilder();
        for (Parcel parcel : parcels) {
            text.append(parcel.id()).append(' ');
        }
        return text.toString().strip();
    }

    public static void main(String[] args) {
        List<Parcel> parcels = new ArrayList<>(List.of(new Parcel("P-1", 30, "B"), new Parcel("P-2", 10, "B"),
                new Parcel("P-3", 20, "A"), new Parcel("P-4", 10, null)));

        Comparator<Parcel> byWeight = (first, second) -> Integer.compare(first.weight(), second.weight());
        parcels.sort(byWeight);
        System.out.println("by weight:            " + ids(parcels));

        parcels.sort(Comparator.comparing(Parcel::id).reversed());
        System.out.println("by id, reversed:      " + ids(parcels));

        Comparator<Parcel> byZone = Comparator.comparing(Parcel::zone, Comparator.nullsFirst(Comparator.naturalOrder()));
        parcels.sort(byZone.thenComparing(Comparator.comparingInt(Parcel::weight).reversed()));
        System.out.println("by zone, then weight: " + ids(parcels));

        Collections.sort(parcels, byWeight.thenComparing(Parcel::id));
        System.out.println("by weight, then id:   " + ids(parcels));

        List<String> codes = new ArrayList<>(List.of("kb", "MS", "Cb", "ab"));
        codes.sort(Comparator.reverseOrder());
        System.out.print(codes + " ");
        codes.sort(String.CASE_INSENSITIVE_ORDER);
        System.out.print(codes + " ");
        codes.sort(Comparator.comparing(String::length).thenComparing(Comparator.naturalOrder()));
        System.out.println(codes);

        String[] array = {"kb", "MS", "Cb"};
        Arrays.sort(array, Comparator.reverseOrder());
        System.out.println(Arrays.toString(array) + " " + Collections.max(codes, String.CASE_INSENSITIVE_ORDER));
    }
}
