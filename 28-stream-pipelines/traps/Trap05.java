// expect: throws java.lang.ClassCastException
// > the pipeline was built
import java.util.stream.Stream;

public class Trap05 {
    record Label(String text) {
    }

    public static void main(String[] args) {
        Stream<Label> sorted = Stream.of(new Label("b"), new Label("a")).sorted();
        System.out.println("the pipeline was built");
        System.out.println(sorted.toList());
    }
}
