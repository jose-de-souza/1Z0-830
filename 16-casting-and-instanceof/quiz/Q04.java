// expect: output
// > long abcd, other, number 42, other
public class Q04 {
    static String describe(Object value) {
        if (value instanceof String text && text.length() > 3) {
            return "long " + text;
        }
        if (!(value instanceof Integer number)) {
            return "other";
        }
        return "number " + (number + 1);
    }

    public static void main(String[] args) {
        System.out.println(describe("abcd") + ", " + describe("abc") + ", " + describe(41) + ", " + describe(null));
    }
}
