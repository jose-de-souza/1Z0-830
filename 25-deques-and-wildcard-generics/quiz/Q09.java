// expect: does not compile
// message: Instance method <T>three(T...) is neither final nor private.
// message: Method <T>five(List<T>) is not a varargs method.
// message: 2 errors
import java.util.List;

public class Q09 {
    @SafeVarargs
    static <T> int one(T... items) {
        return items.length;
    }

    @SafeVarargs
    final <T> int two(T... items) {
        return items.length;
    }

    @SafeVarargs
    <T> int three(T... items) {
        return items.length;
    }

    @SafeVarargs
    private <T> int four(T... items) {
        return items.length;
    }

    @SafeVarargs
    static <T> int five(List<T> items) {
        return items.size();
    }

    public static void main(String[] args) {
        Q09 quiz = new Q09();
        System.out.println(one(1, 2) + quiz.two(1) + quiz.three(1) + quiz.four(1) + five(List.of(1)));
    }
}
