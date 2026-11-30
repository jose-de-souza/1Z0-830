// objective: Controlling Program Flow
// key: A
// expect: output
// > false true 2 KB!
public class Q39 {
    static int calls = 0;

    static boolean check(boolean value) {
        calls++;
        return value;
    }

    public static void main(String[] args) {
        Object item = "KB-21";
        boolean first = check(false) && check(true) | check(true);
        boolean second = check(true) || check(false);
        String text = item instanceof String s && s.length() > 3 ? s.substring(0, 2) : "none";
        if (!(item instanceof Integer number)) {
            text += "!";
        } else {
            text += number;
        }
        System.out.println(first + " " + second + " " + calls + " " + text);
    }
}
