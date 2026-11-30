// objective: Working with Streams and Lambda Expressions
// key: B
// expect: output
// > [id-7] 42 v 3
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q15 {
    public static void main(String[] args) {
        Supplier<List<String>> maker = ArrayList::new;
        Function<String, Integer> parse = Integer::valueOf;
        String prefix = "id-";
        Function<String, String> tag = prefix::concat;
        BiFunction<String, Integer, Character> at = String::charAt;
        Function<Integer, int[]> array = int[]::new;
        List<String> list = maker.get();
        list.add(tag.apply("7"));
        System.out.println(list + " " + (parse.apply("40") + 2) + " " + at.apply("java", 2) + " " + array.apply(3).length);
    }
}
