// expect: does not compile
// message: Instance method <T>c(T...) is neither final nor private
// message: Method <T>e(List<T>) is not a varargs method
// message: 2 errors
import java.util.List;

public class Q05 {
    static class Tools {
        @SafeVarargs
        static <T> int a(T... items) {
            return items.length;
        }

        @SafeVarargs
        final <T> int b(T... items) {
            return items.length;
        }

        @SafeVarargs
        <T> int c(T... items) {
            return items.length;
        }

        @SafeVarargs
        private <T> int d(T... items) {
            return items.length;
        }

        @SafeVarargs
        static <T> int e(List<T> items) {
            return items.size();
        }

        @SafeVarargs
        Tools(List<String>... lists) {
            System.out.println(lists.length + d("x"));
        }
    }

    public static void main(String[] args) {
        System.out.println(Tools.a(1, 2) + new Tools(List.of("KB")).b("x"));
    }
}
