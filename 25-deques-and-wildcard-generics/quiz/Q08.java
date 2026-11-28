// expect: output
// > kb:2 empty:1 ms:2 [null, null][null]
import java.util.ArrayList;
import java.util.List;

public class Q08 {
    static String show(List<?> list) {
        Object first = list.isEmpty() ? "empty" : list.get(0);
        list.remove(first);
        list.add(null);
        return first + ":" + list.size();
    }

    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("kb", "ms"));
        List<Integer> numbers = new ArrayList<>();
        System.out.println(show(codes) + " " + show(numbers) + " " + show(codes) + " " + codes + numbers);
    }
}
