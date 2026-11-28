// expect: output
// > {a=15, b=1, z=5}
import java.util.Map;
import java.util.TreeMap;

public class Q04 {
    public static void main(String[] args) {
        Map<Character, Integer> counts = new TreeMap<>();
        for (char letter : "banana".toCharArray()) {
            counts.merge(letter, 1, Integer::sum);
        }
        counts.merge('n', -2, (old, added) -> old + added == 0 ? null : old + added);
        counts.merge('z', 5, (old, added) -> old * added);
        counts.merge('a', 5, (old, added) -> old * added);
        System.out.println(counts);
    }
}
