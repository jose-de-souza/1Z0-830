// expect: output
// > 10 20 null {10=a, 20=b} {40=d} d 30
import java.util.Map;
import java.util.TreeMap;

public class Q06 {
    public static void main(String[] args) {
        TreeMap<Integer, String> map = new TreeMap<>(Map.of(30, "c", 10, "a", 20, "b", 40, "d"));
        System.out.println(map.firstKey() + " " + map.floorKey(25) + " " + map.higherKey(40) + " "
                + map.headMap(30) + " " + map.tailMap(30, false) + " " + map.pollLastEntry().getValue() + " "
                + map.lastEntry().getKey());
    }
}
