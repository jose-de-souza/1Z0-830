// expect: output
// > true [1, 3, 4, 5] true [4] true true [1, 4] false
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

public class Q07 {
    public static void main(String[] args) {
        Collection<Integer> stock = new TreeSet<>(List.of(5, 1, 3));
        Collection<Integer> order = new ArrayList<>(List.of(3, 3, 4));
        System.out.print(stock.addAll(order) + " " + stock + " ");
        System.out.print(order.removeAll(List.of(3)) + " " + order + " ");
        System.out.print(stock.containsAll(order) + " " + stock.retainAll(List.of(1, 4, 9)) + " " + stock + " ");
        System.out.println(stock.addAll(List.of(1, 4)));
    }
}
