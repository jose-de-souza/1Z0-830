// objective: Working with Streams and Lambda Expressions
// key: D
// expect: output
// > {3=[A, C], 4=[B]}
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Q31 {
    public static void main(String[] args) {
        var result = Stream.of("bear", "ant", "cat", "ant")
                .collect(Collectors.groupingBy(
                        String::length,
                        TreeMap::new,
                        Collectors.mapping(text -> text.toUpperCase().charAt(0), Collectors.toCollection(TreeSet::new))));
        System.out.println(result);
    }
}
