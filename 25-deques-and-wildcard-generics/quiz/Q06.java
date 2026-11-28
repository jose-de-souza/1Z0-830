// expect: output
// > 3 6.0 3.0 7.0
import java.util.ArrayList;
import java.util.List;

public class Q06 {
    static double total(List<? extends Number> values) {
        double sum = 0;
        for (Number value : values) {
            sum += value.intValue();
        }
        return sum;
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1, 2));
        List<? extends Number> view = integers;
        integers.add(3);
        List<Double> doubles = List.of(1.9, 2.9);
        System.out.println(view.size() + " " + total(view) + " " + total(doubles) + " " + total(List.of(7L)));
    }
}
