// expect: output
// > true 1
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Trap04Fixed {
    public static void main(String[] args) {
        List<String> basket = new ArrayList<>(List.of("KB-21"));
        Set<List<String>> baskets = new HashSet<>();
        baskets.add(List.copyOf(basket));
        basket.add("MS-10");
        System.out.println(baskets.contains(List.of("KB-21")) + " " + baskets.size());
    }
}
