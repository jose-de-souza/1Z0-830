// expect: output
// > 9 pear Integer String Long Character
import java.util.List;

public class Q08 {
    static <T extends Comparable<T>> T top(List<T> items) {
        T best = items.get(0);
        for (T item : items) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }

    static <T> String describe(T value) {
        return value.getClass().getSimpleName();
    }

    public static void main(String[] args) {
        System.out.println(top(List.of(3, 9, 4)) + " " + top(List.of("pear", "Fig", "apple")) + " "
                + describe(7) + " " + describe("7") + " " + Q08.<Object>describe(7L) + " " + describe('7'));
    }
}
