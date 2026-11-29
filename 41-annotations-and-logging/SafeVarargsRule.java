import java.util.ArrayList;
import java.util.List;

public class SafeVarargsRule {
    // Safe: the method only reads the array that the compiler made for the arguments.
    @SafeVarargs
    static <T> List<T> listOf(T... items) {
        List<T> list = new ArrayList<>();
        for (T item : items) {
            list.add(item);
        }
        return list;
    }

    static class Basket<T> {
        private final List<T> items = new ArrayList<>();

        @SafeVarargs
        Basket(T... first) {
            addAll(first);
        }

        @SafeVarargs
        final void addAll(T... more) {
            for (T item : more) {
                items.add(item);
            }
        }

        @SafeVarargs
        private int countOf(T... wanted) {
            int count = 0;
            for (T item : wanted) {
                if (items.contains(item)) {
                    count++;
                }
            }
            return count;
        }

        int both(T one, T other) {
            return countOf(one, other);
        }
    }

    // Not safe, and the annotation is a lie: the method writes into the array.
    @SafeVarargs
    @SuppressWarnings("varargs")
    static String firstOfFirst(List<String>... lists) {
        Object[] array = lists;
        array[0] = List.of(42);
        return lists[0].get(0);
    }

    public static void main(String[] args) {
        List<List<String>> rows = listOf(List.of("KB-21"), List.of("MS-10", "HD-5"));
        System.out.println(rows);

        Basket<String> basket = new Basket<>("KB-21");
        basket.addAll("MS-10", "HD-5");
        System.out.println(basket.both("KB-21", "XX-0"));

        try {
            System.out.println(firstOfFirst(List.of("KB-21")));
        } catch (ClassCastException e) {
            System.out.println("ClassCastException");
        }
    }
}
