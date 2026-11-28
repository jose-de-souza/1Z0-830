import java.util.ArrayList;
import java.util.List;

/** Writes into lists through a lower-bounded wildcard. */
public class LowerBounds {
    static void addDefaults(List<? super Integer> target) {
        target.add(1);
        target.add(Integer.valueOf(2));
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>();
        List<Number> numbers = new ArrayList<>(List.of(0.5));
        List<Object> objects = new ArrayList<>(List.of("text"));
        addDefaults(integers);
        addDefaults(numbers);
        addDefaults(objects);
        System.out.println(integers + " " + numbers + " " + objects);

        List<? super Integer> sink = numbers;
        sink.add(3);
        Object read = sink.get(0);
        System.out.println(read + " " + sink.size() + " " + sink.contains(3));
    }
}
