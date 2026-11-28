import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/** Combines both wildcards in methods that move elements from one collection to another. */
public class Transfers {
    static <T> void copy(Collection<? extends T> source, Collection<? super T> target) {
        for (T element : source) {
            target.add(element);
        }
    }

    static <T extends Comparable<? super T>> T greatest(Collection<? extends T> values) {
        T greatest = null;
        for (T value : values) {
            if (greatest == null || value.compareTo(greatest) > 0) {
                greatest = value;
            }
        }
        return greatest;
    }

    static class Parcel implements Comparable<Parcel> {
        final int weight;

        Parcel(int weight) {
            this.weight = weight;
        }

        @Override
        public int compareTo(Parcel other) {
            return Integer.compare(weight, other.weight);
        }
    }

    static class ExpressParcel extends Parcel {
        ExpressParcel(int weight) {
            super(weight);
        }
    }

    public static void main(String[] args) {
        List<Integer> integers = List.of(1, 2, 3);
        List<Number> numbers = new ArrayList<>(List.of(0.5));
        List<Object> objects = new ArrayList<>();
        copy(integers, numbers);
        copy(integers, objects);
        copy(numbers, objects);
        System.out.println(numbers + " " + objects);

        List<ExpressParcel> express = List.of(new ExpressParcel(5), new ExpressParcel(12), new ExpressParcel(7));
        ExpressParcel heaviest = greatest(express);
        System.out.println(heaviest.weight + " " + greatest(integers) + " " + greatest(List.of("kb", "MS")));
    }
}
