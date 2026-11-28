import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Refers to a method of one particular object. */
public class BoundReferences {
    private final String source;

    BoundReferences(String source) {
        this.source = source;
    }

    String label(String text) {
        return "[" + source + "] " + text;
    }

    Function<String, String> labeler() {
        return this::label;
    }

    public static void main(String[] args) {
        BoundReferences importer = new BoundReferences("IMPORT");
        Function<String, String> lambda = text -> importer.label(text);
        Function<String, String> reference = importer::label;
        System.out.println(lambda.apply("O-1") + " " + reference.apply("O-1") + " "
                + new BoundReferences("WEB").labeler().apply("O-2"));

        List<String> log = new ArrayList<>();
        Consumer<String> store = log::add;
        Consumer<String> print = System.out::println;
        Predicate<String> known = List.of("KB-21", "MS-10")::contains;
        Supplier<Integer> size = log::size;
        store.andThen(print).accept("stored and printed");
        System.out.println(known.test("KB-21") + " " + known.test("x") + " " + size.get());

        StringBuilder builder = new StringBuilder("a");
        Supplier<Integer> length = builder::length;
        builder.append("bcd");
        System.out.print(length.get() + " ");
        builder = new StringBuilder("replaced object");
        System.out.println(length.get());
    }
}
