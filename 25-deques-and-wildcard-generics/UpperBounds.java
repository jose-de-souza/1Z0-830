import java.util.ArrayList;
import java.util.List;

/** Reads from lists through an upper-bounded wildcard. */
public class UpperBounds {
    static Number largest(List<? extends Number> numbers) {
        Number largest = numbers.get(0);
        for (Number number : numbers) {
            if (number.doubleValue() > largest.doubleValue()) {
                largest = number;
            }
        }
        return largest;
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(4, 9, 2));
        List<Double> doubles = List.of(1.5, 0.5);

        List<? extends Number> view = integers;
        Number first = view.get(0);
        Object alsoFine = view.get(1);
        System.out.println(first + " " + alsoFine + " " + view.size() + " " + view.contains(9));

        view.add(null);
        System.out.print(view + " ");
        view.remove(null);
        view.remove(Integer.valueOf(4));
        integers.add(7);
        System.out.println(view + " " + largest(integers) + " " + largest(doubles));

        view = doubles;
        System.out.println(view.get(0).getClass().getSimpleName());
    }
}
