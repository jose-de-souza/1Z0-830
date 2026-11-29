// objective: Working with Arrays and Collections
// key: C
// expect: output
// > 20 null {10=a} 30 10 2
import java.util.Map;
import java.util.TreeMap;

public class Q22 {
    public static void main(String[] args) {
        TreeMap<Integer, String> map = new TreeMap<>(Map.of(10, "a", 20, "b", 30, "c"));
        System.out.println(map.floorKey(25) + " " + map.higherKey(30) + " " + map.headMap(20) + " "
                + map.descendingMap().firstKey() + " " + map.pollFirstEntry().getKey() + " " + map.size());
    }
}
