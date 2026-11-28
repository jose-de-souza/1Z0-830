// expect: output
// > desk ink 3 pen true
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;

public class Q03 {
    record Item(String name, int price) implements Comparable<Item> {
        @Override
        public int compareTo(Item other) {
            return other.price - price;
        }
    }

    public static void main(String[] args) {
        List<Item> items = new ArrayList<>(List.of(new Item("pen", 2), new Item("desk", 90), new Item("ink", 2),
                new Item("lamp", 30)));
        Collections.sort(items);
        TreeSet<Item> set = new TreeSet<>(items);
        System.out.println(items.get(0).name() + " " + items.get(3).name() + " " + set.size() + " "
                + set.last().name() + " " + set.contains(new Item("cup", 30)));
    }
}
