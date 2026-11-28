// expect: output
// > 1
import java.util.Comparator;

public class Trap08Fixed {
    record Parcel(String id, int weight) {
    }

    public static void main(String[] args) {
        Comparator<Parcel> heaviestFirst = Comparator.comparing(Parcel::weight).reversed();
        System.out.println(heaviestFirst.compare(new Parcel("P-1", 10), new Parcel("P-2", 30)));
    }
}
