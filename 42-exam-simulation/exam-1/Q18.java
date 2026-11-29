// objective: Managing Concurrent Code Execution
// key: A
// expect: output
// > [a, b, A, B] CME 3 {k=2}
import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class Q18 {
    public static void main(String[] args) {
        List<String> copying = new CopyOnWriteArrayList<>(List.of("a", "b"));
        for (String item : copying) {
            copying.add(item.toUpperCase());
        }
        List<String> plain = new ArrayList<>(List.of("a", "b"));
        String result = "ok";
        try {
            for (String item : plain) {
                plain.add(item.toUpperCase());
            }
        } catch (ConcurrentModificationException e) {
            result = "CME";
        }
        Map<String, Integer> hits = new ConcurrentHashMap<>();
        hits.merge("k", 1, Integer::sum);
        hits.merge("k", 1, Integer::sum);
        System.out.println(copying + " " + result + " " + plain.size() + " " + hits);
    }
}
