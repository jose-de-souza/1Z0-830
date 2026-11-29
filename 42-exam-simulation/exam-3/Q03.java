// objective: Working with Streams and Lambda Expressions
// key: D
// expect: output
// > 2 used a2
import java.util.function.Supplier;
import java.util.stream.Stream;

public class Q03 {
    public static void main(String[] args) {
        Stream<String> stream = Stream.of("b", "a");
        long count = stream.count();
        String result;
        try {
            stream.forEach(text -> { });
            result = "again";
        } catch (IllegalStateException e) {
            result = "used";
        }
        Supplier<Stream<String>> source = () -> Stream.of("b", "a");
        System.out.println(count + " " + result + " " + source.get().sorted().findFirst().get() + source.get().count());
    }
}
