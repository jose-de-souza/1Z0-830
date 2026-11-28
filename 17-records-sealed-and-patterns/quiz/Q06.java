// expect: does not compile
// message: case String text -> "text";
// message: this case label is dominated by a preceding case label
// message: 1 error
public class Q06 {
    static String kind(Object value) {
        return switch (value) {
            case Integer number when number > 0 -> "positive";
            case Integer number -> "integer";
            case CharSequence characters -> "characters";
            case String text -> "text";
            case Number number -> "number";
            default -> "other";
        };
    }

    public static void main(String[] args) {
        System.out.println(kind(7) + " " + kind("seven") + " " + kind(7.0));
    }
}
