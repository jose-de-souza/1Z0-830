// expect: output
// > empty kb object abab
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

public class Q05 {
    static class Box {
        final String text;

        Box() {
            this("empty");
        }

        Box(String text) {
            this.text = text;
        }

        Box(String text, Integer times) {
            this.text = text.repeat(times);
        }

        Box(Object anything) {
            this.text = "object";
        }
    }

    public static void main(String[] args) {
        Supplier<Box> a = Box::new;
        Function<String, Box> b = Box::new;
        Function<Integer, Box> c = Box::new;
        BiFunction<String, Integer, Box> d = Box::new;
        System.out.println(a.get().text + " " + b.apply("kb").text + " " + c.apply(7).text + " "
                + d.apply("ab", 2).text);
    }
}
