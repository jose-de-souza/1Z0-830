// expect: output
// > 5 100 5 -1 100
public class Q10 {
    static int score(Object value) {
        if (value instanceof CharSequence characters) {
            return characters.length();
        }
        if (value instanceof Number number && number.intValue() > 10) {
            return 100;
        }
        if (value instanceof Integer whole) {
            return whole;
        }
        return -1;
    }

    public static void main(String[] args) {
        System.out.println(score("abc") + score(new StringBuilder("ab")) + " " + score(50) + " " + score(5)
                + " " + score(5.0) + " " + score(99.9));
    }
}
