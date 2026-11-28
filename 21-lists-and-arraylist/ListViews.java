import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Converts between lists and arrays, and shows that subList is a view. */
public class ListViews {
    public static void main(String[] args) {
        List<String> stock = new ArrayList<>(List.of("A", "B", "C", "D", "E"));

        Object[] objects = stock.toArray();
        String[] strings = stock.toArray(new String[0]);
        strings[0] = "changed in the array";
        System.out.println(objects.length + " " + strings.length + " " + stock.get(0));

        List<String> middle = stock.subList(1, 4);
        System.out.println(middle + " " + middle.size());
        middle.set(0, "b");
        middle.remove("C");
        System.out.println(stock);
        middle.clear();
        System.out.println(stock);

        List<String> part = stock.subList(0, 1);
        stock.add("F");
        try {
            System.out.println(part.size());
        } catch (java.util.ConcurrentModificationException problem) {
            System.out.println("the view is no longer usable");
        }

        Integer[] boxes = {3, 1, 2};
        List<Integer> backed = Arrays.asList(boxes);
        int[] primitives = {3, 1, 2};
        List<int[]> oneElement = Arrays.asList(primitives);
        System.out.println(backed.size() + " " + oneElement.size());
    }
}
