import java.util.ArrayList;
import java.util.List;

/** Shows what is left of type arguments when the program runs: nothing. */
public class Erasure {
    @SuppressWarnings({"rawtypes", "unchecked"})
    static void pollute(List<String> strings) {
        List raw = strings;
        raw.add(42);
    }

    public static void main(String[] args) {
        List<String> strings = new ArrayList<>();
        List<Integer> numbers = new ArrayList<>();
        System.out.println((strings.getClass() == numbers.getClass()) + " " + strings.getClass().getSimpleName()
                + " " + (strings instanceof List<?>) + " " + (strings instanceof ArrayList<String>));

        strings.add("KB-21");
        pollute(strings);
        System.out.println(strings + " " + strings.size());
        Object second = strings.get(1);
        System.out.println(second.getClass().getSimpleName());
        try {
            String text = strings.get(1);
            System.out.println(text);
        } catch (ClassCastException problem) {
            System.out.println("ClassCastException: the cast was added by the compiler");
        }
    }
}
