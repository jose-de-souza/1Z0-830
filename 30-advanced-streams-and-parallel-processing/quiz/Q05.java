// expect: output
// > 10 30 kmh
import java.util.List;

public class Q05 {
    public static void main(String[] args) {
        List<String> words = List.of("kb", "mouse", "hub");
        int a = words.stream().reduce(0, (total, word) -> total + word.length(), (left, right) -> left * 1000 + right);
        int b = words.stream().map(String::length).reduce(1, (left, right) -> left * right);
        String c = words.stream().reduce("", (text, word) -> text + word.charAt(0), (left, right) -> right + left);
        System.out.println(a + " " + b + " " + c);
    }
}
