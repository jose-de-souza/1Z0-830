// expect: does not compile
// message: cannot find symbol
// message: method weight()
// message: location: variable parcel of type Object
import java.util.Comparator;

public class Trap08 {
    record Parcel(String id, int weight) {
    }

    public static void main(String[] args) {
        Comparator<Parcel> heaviestFirst = Comparator.comparing(parcel -> parcel.weight()).reversed();
        System.out.println(heaviestFirst.compare(new Parcel("P-1", 10), new Parcel("P-2", 30)));
    }
}
