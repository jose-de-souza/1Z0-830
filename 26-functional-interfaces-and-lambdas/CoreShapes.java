import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Uses the four basic interfaces of java.util.function. */
public class CoreShapes {
    public static void main(String[] args) {
        Supplier<String> campaign = () -> "CART10";
        Consumer<String> printer = text -> System.out.println("printed " + text);
        Predicate<String> isShort = text -> text.length() < 4;
        Function<String, Integer> length = text -> text.length();

        String code = campaign.get();
        printer.accept(code);
        boolean answer = isShort.test(code);
        int size = length.apply(code);
        System.out.println(answer + " " + size);

        List<String> skus = new ArrayList<>(List.of("kb-21", "ms", "cb-7", "hd"));
        skus.removeIf(isShort);
        skus.replaceAll(text -> text.toUpperCase());
        skus.forEach(printer);

        Supplier<List<String>> listMaker = () -> new ArrayList<>();
        List<String> first = listMaker.get();
        List<String> second = listMaker.get();
        first.add("x");
        System.out.println(first + " " + second + " " + (first == second));
    }
}
