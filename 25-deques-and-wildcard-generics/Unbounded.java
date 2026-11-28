import java.util.ArrayList;
import java.util.List;

/** Uses the unbounded wildcard for code that does not care about the element type. */
public class Unbounded {
    static String describe(List<?> list) {
        StringBuilder text = new StringBuilder(list.size() + ":");
        for (Object element : list) {
            text.append(' ').append(element);
        }
        return text.toString();
    }

    static int countNulls(List<?> list) {
        int count = 0;
        for (Object element : list) {
            if (element == null) {
                count++;
            }
        }
        return count;
    }

    public static void main(String[] args) {
        List<String> codes = new ArrayList<>(List.of("KB-21", "MS-10"));
        List<Integer> quantities = new ArrayList<>(List.of(8, 3));
        System.out.println(describe(codes) + " | " + describe(quantities));

        List<?> unknown = codes;
        unknown.add(null);
        unknown.remove("KB-21");
        Object first = unknown.get(0);
        System.out.println(first + " " + countNulls(unknown) + " " + codes);
        unknown.clear();
        System.out.println(codes.isEmpty());
    }
}
