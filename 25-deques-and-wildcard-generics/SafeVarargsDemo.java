import java.util.ArrayList;
import java.util.List;

/** Declares generic varargs methods and silences the warning where the method is safe. */
public class SafeVarargsDemo {
    @SafeVarargs
    static <T> List<T> listOf(T... items) {
        List<T> result = new ArrayList<>();
        for (T item : items) {
            result.add(item);
        }
        return result;
    }

    @SafeVarargs
    static <T> List<T> combine(List<? extends T>... sources) {
        List<T> result = new ArrayList<>();
        for (List<? extends T> source : sources) {
            result.addAll(source);
        }
        return result;
    }

    @SafeVarargs
    private int count(List<String>... groups) {
        return groups.length;
    }

    @SafeVarargs
    final int countAll(List<String>... groups) {
        int total = 0;
        for (List<String> group : groups) {
            total += group.size();
        }
        return total;
    }

    public static void main(String[] args) {
        List<String> codes = listOf("KB-21", "MS-10");
        List<Number> mixed = combine(List.of(1, 2), List.of(2.5));
        SafeVarargsDemo demo = new SafeVarargsDemo();
        System.out.println(codes + " " + mixed + " " + demo.count(codes, codes) + " "
                + demo.countAll(codes, List.of("CB-7")));
    }
}
