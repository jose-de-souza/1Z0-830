import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** Writes the same lambdas in every legal form. */
public class LambdaSyntax {
    public static void main(String[] args) {
        Function<String, Integer> shortest = text -> text.length();
        Function<String, Integer> withParentheses = (text) -> text.length();
        Function<String, Integer> withType = (String text) -> text.length();
        Function<String, Integer> withVar = (var text) -> text.length();
        Function<String, Integer> withBlock = text -> {
            int length = text.length();
            return length;
        };
        System.out.println(shortest.apply("kb") + withParentheses.apply("kb") + withType.apply("kb")
                + withVar.apply("kb") + withBlock.apply("kb"));

        Supplier<String> noParameters = () -> "CART10";
        BiFunction<Integer, Integer, Integer> two = (price, quantity) -> price * quantity;
        BiFunction<Integer, Integer, Integer> twoTyped = (Integer price, Integer quantity) -> price * quantity;
        BiFunction<Integer, Integer, Integer> twoVar = (final var price, var quantity) -> price * quantity;
        System.out.println(noParameters.get() + " " + two.apply(600, 2) + " " + twoTyped.apply(600, 2) + " "
                + twoVar.apply(600, 2));

        Runnable nothing = () -> { };
        Runnable statement = () -> System.out.println("run");
        nothing.run();
        statement.run();
    }
}
