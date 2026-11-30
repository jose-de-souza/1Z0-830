// objective: Controlling Program Flow
// key: E
// expect: does not compile
// message: this case label is dominated by a preceding case label
public class Q46 {
    static String describe(Object value) {
        return switch (value) {
            case null -> "nothing";
            case CharSequence text -> "text of " + text.length();
            case String word when word.isEmpty() -> "empty";
            case Integer number when number > 10 -> "big";
            case Integer number -> "small";
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(describe("") + ", " + describe(7) + ", " + describe(null));
    }
}
