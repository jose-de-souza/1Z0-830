import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/** Shows that the target type decides what a method reference means. */
public class Resolution {
    static String describe(Object value) {
        return "object " + value;
    }

    static String describe(String first, String second) {
        return "two strings " + first + second;
    }

    public static void main(String[] args) {
        Function<String, Integer> oneArgument = Integer::parseInt;
        BiFunction<String, Integer, Integer> withRadix = Integer::parseInt;
        System.out.println(oneArgument.apply("101") + " " + withRadix.apply("101", 2));

        Function<String, String> one = Resolution::describe;
        BiFunction<String, String, String> two = Resolution::describe;
        System.out.println(one.apply("a") + ", " + two.apply("a", "b"));

        Function<String, Integer> boxed = String::length;
        ToIntFunction<String> primitive = String::length;
        Function<String, Object> wider = String::length;
        System.out.println(boxed.apply("kb") + " " + primitive.applyAsInt("kb") + " " + wider.apply("kb"));

        List<String> log = new ArrayList<>();
        Consumer<String> ignoresResult = log::add;
        Function<String, Boolean> usesResult = log::add;
        ignoresResult.accept("a");
        System.out.println(usesResult.apply("b") + " " + log);

        Supplier<String> text = "kb-21"::toUpperCase;
        Function<String, String> same = String::toUpperCase;
        System.out.println(text.get() + " " + same.apply("ms-10"));
    }
}
