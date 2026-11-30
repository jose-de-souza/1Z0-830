// objective: Managing Concurrent Code Execution
// key: C
// expect: output
// > 500 500 1000 999
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.IntStream;

public class Q26 {
    public static void main(String[] args) {
        ConcurrentHashMap<Boolean, Integer> counts = new ConcurrentHashMap<>();
        IntStream.rangeClosed(1, 1000).parallel().forEach(i -> counts.merge(i % 2 == 0, 1, Integer::sum));
        List<Integer> shared = Collections.synchronizedList(new ArrayList<>());
        IntStream.range(0, 1000).parallel().forEach(shared::add);
        List<Integer> collected = IntStream.range(0, 1000).parallel().boxed().toList();
        System.out.println(counts.get(true) + " " + counts.get(false) + " " + shared.size() + " " + collected.get(999));
    }
}
