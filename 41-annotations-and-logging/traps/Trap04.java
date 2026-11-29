// expect: does not compile
// message: Invalid SafeVarargs annotation. Method <T>first(List<T>) is not a varargs method.
import java.util.List;

public class Trap04 {
    @SafeVarargs
    static <T> T first(List<T> items) {
        return items.get(0);
    }

    public static void main(String[] args) {
        System.out.println(first(List.of("KB", "MS")));
    }
}
