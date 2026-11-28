// expect: output
// > KB-21 [KB-22, HD-5, MS-10, KB-21, X, CB-7, MS-10]
// > true KB-22 [HD-5, MS-10, X, CB-7, MS-10]
// > [HD-5, MS-10, X, CB-7] 1 [HD-5, MS-10, CB-7]
// > [AA-1, CB-7, HD-5, MS-10] [CB-7, HD-5, MS-10] true
// > [4, 2] 6
// > the snapshot cannot change
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class CartLines {
    static List<String> withoutDuplicates(List<String> skus) {
        List<String> result = new ArrayList<>();
        for (String sku : skus) {
            if (!result.contains(sku)) {
                result.add(sku);
            }
        }
        return result;
    }

    static int removeShort(List<String> skus, int minimumLength) {
        int removed = 0;
        Iterator<String> iterator = skus.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().length() < minimumLength) {
                iterator.remove();
                removed++;
            }
        }
        return removed;
    }

    public static void main(String[] args) {
        List<String> received = List.of("KB-21", "MS-10", "KB-21", "X", "CB-7", "MS-10");
        List<String> cart = new ArrayList<>(received);

        cart.add(1, "HD-5");
        String replaced = cart.set(0, "KB-22");
        System.out.println(replaced + " " + cart);

        System.out.println(cart.remove("KB-21") + " " + cart.remove(0) + " " + cart);

        List<String> unique = withoutDuplicates(cart);
        System.out.println(unique + " " + removeShort(unique, 4) + " " + unique);

        Collections.sort(unique);
        List<String> snapshot = List.copyOf(unique);
        unique.addFirst("AA-1");
        System.out.println(unique + " " + snapshot + " " + snapshot.equals(unique.subList(1, unique.size())));

        List<Integer> quantities = new ArrayList<>(List.of(4, 2, 1, 2));
        quantities.remove(2);
        quantities.remove(Integer.valueOf(2));
        System.out.println(quantities + " " + received.size());

        try {
            snapshot.add("late");
        } catch (UnsupportedOperationException problem) {
            System.out.println("the snapshot cannot change");
        }
    }
}
