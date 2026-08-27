import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class DequeGenericsExample {
    static double total(List<? extends Number> source) {
        double sum = 0;
        for (Number number : source) {
            sum += number.doubleValue();
        }
        return sum;
    }

    static void addDefaults(List<? super Integer> target) {
        target.add(10);
        target.add(20);
    }

    @SafeVarargs
    static <T> List<T> combine(List<? extends T>... sources) {
        List<T> result = new ArrayList<>();
        for (List<? extends T> source : sources) {
            result.addAll(source);
        }
        return List.copyOf(result);
    }

    public static void main(String[] arguments) {
        Deque<String> tasks = new ArrayDeque<>();
        tasks.offerLast("compile");
        tasks.offerLast("test");
        tasks.offerFirst("format");

        System.out.println(tasks.pollFirst());
        System.out.println(tasks.peekLast());

        List<Number> numbers = new ArrayList<>();
        addDefaults(numbers);
        System.out.println(total(numbers));
        System.out.println(combine(List.of(1, 2), List.of(3, 4)));
    }
}