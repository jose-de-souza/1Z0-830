import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/** Builds larger functions out of smaller ones. */
public class Composition {
    public static void main(String[] args) {
        Predicate<String> startsWithK = text -> text.startsWith("K");
        Predicate<String> isLong = text -> text.length() > 4;
        System.out.println(startsWithK.and(isLong).test("KB-21") + " " + startsWithK.and(isLong).test("KB") + " "
                + startsWithK.or(isLong).test("MS-10") + " " + startsWithK.negate().test("KB") + " "
                + Predicate.not(isLong).test("KB") + " " + Predicate.isEqual("KB").test("KB"));

        Predicate<String> loudLong = text -> {
            System.out.print("[second test runs] ");
            return text.length() > 4;
        };
        System.out.println(startsWithK.and(loudLong).test("MS-10"));
        System.out.println(startsWithK.or(loudLong).test("MS-10"));

        Function<Integer, Integer> addTen = number -> number + 10;
        Function<Integer, Integer> doubled = number -> number * 2;
        System.out.println(addTen.andThen(doubled).apply(5) + " " + addTen.compose(doubled).apply(5) + " "
                + Function.<Integer>identity().apply(5) + " " + UnaryOperator.<String>identity().apply("same"));

        Function<String, Integer> length = text -> text.length();
        Function<String, String> described = length.andThen(number -> "length " + number);
        System.out.println(described.apply("KB-21"));

        Consumer<String> first = text -> System.out.print("first " + text + ", ");
        Consumer<String> second = text -> System.out.println("second " + text);
        first.andThen(second).accept("KB");
    }
}
