// expect: does not compile
// message: copy(numbers, integers);
// message: copy(strings, numbers);
// message: 2 errors
import java.util.ArrayList;
import java.util.List;

public class Q07 {
    static <T> void copy(List<? extends T> source, List<? super T> target) {
        target.addAll(source);
    }

    public static void main(String[] args) {
        List<Integer> integers = new ArrayList<>(List.of(1));
        List<Number> numbers = new ArrayList<>();
        List<Object> objects = new ArrayList<>();
        List<String> strings = new ArrayList<>(List.of("x"));
        copy(integers, numbers);
        copy(integers, objects);
        copy(numbers, integers);
        copy(integers, integers);
        copy(strings, numbers);
        copy(strings, objects);
        System.out.println(numbers.size() + objects.size());
    }
}
