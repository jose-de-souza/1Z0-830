// expect: output
// > the pipeline was built
// > [Label[text=a], Label[text=b]]
import java.util.Comparator;
import java.util.stream.Stream;

public class Trap05Fixed {
    record Label(String text) {
    }

    public static void main(String[] args) {
        Stream<Label> sorted = Stream.of(new Label("b"), new Label("a")).sorted(Comparator.comparing(Label::text));
        System.out.println("the pipeline was built");
        System.out.println(sorted.toList());
    }
}
