import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

/** Finds neighbours and ranges in a sorted set. */
public class TreeSetNavigation {
    public static void main(String[] args) {
        NavigableSet<Integer> prices = new TreeSet<>(List.of(40, 10, 30, 20));
        System.out.println(prices + " " + prices.first() + " " + prices.last());
        System.out.println(prices.lower(20) + " " + prices.floor(20) + " " + prices.ceiling(20) + " "
                + prices.higher(20));
        System.out.println(prices.lower(10) + " " + prices.floor(25) + " " + prices.ceiling(25) + " "
                + prices.higher(40));

        System.out.println(prices.headSet(30) + " " + prices.tailSet(30) + " " + prices.subSet(20, 40));
        System.out.println(prices.headSet(30, true) + " " + prices.tailSet(30, false) + " "
                + prices.descendingSet());

        NavigableSet<Integer> cheap = prices.headSet(30, false);
        prices.add(5);
        cheap.remove(10);
        System.out.println(cheap + " " + prices);
        try {
            cheap.add(35);
        } catch (IllegalArgumentException problem) {
            System.out.println("35 is outside the range of the view");
        }

        System.out.println(prices.pollFirst() + " " + prices.pollLast() + " " + prices);
    }
}
