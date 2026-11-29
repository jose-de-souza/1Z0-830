// objective: Using Object-Oriented Concepts in Java
// key: D
// expect: output
// > pear 7 2 3.5 true
import java.util.List;
import java.util.function.Function;

public class Q09 {
    static <T extends Comparable<T>> T max(T first, T second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    static class Box<T> {
        private final T value;

        Box(T value) {
            this.value = value;
        }

        <R> Box<R> map(Function<T, R> function) {
            return new Box<>(function.apply(value));
        }
    }

    static double sum(List<? extends Number> numbers) {
        double total = 0;
        for (Number number : numbers) {
            total += number.doubleValue();
        }
        return total;
    }

    public static void main(String[] args) {
        Box<String> text = new Box<>("kb");
        Box<Integer> length = text.map(String::length);
        System.out.println(max("pear", "apple") + " " + max(3, 7) + " " + length.value + " " + sum(List.of(1, 2.5)) + " "
                + (text.getClass() == length.getClass()));
    }
}
