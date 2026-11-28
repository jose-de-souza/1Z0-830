// expect: output
// > ab;40;true;true;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Q03 {
    public static void main(String[] args) {
        StringBuilder log = new StringBuilder();
        Supplier<String> supplier = () -> "ab";
        Function<String, Integer> function = text -> text.length() * 10;
        Predicate<Integer> predicate = number -> number > 15;
        Consumer<Object> consumer = value -> log.append(value).append(';');

        String text = supplier.get();
        consumer.accept(text);
        int number = function.apply(text + text);
        consumer.accept(number);
        consumer.accept(predicate.test(number));
        consumer.accept(predicate.negate().test(function.apply("a")));
        System.out.println(log);
    }
}
