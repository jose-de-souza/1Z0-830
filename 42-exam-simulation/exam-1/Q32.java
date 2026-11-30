// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: A
// expect: output
// > true false true -2 6.0 b
public class Q32 {
    public static void main(String[] args) {
        Integer a = 127, b = 127;
        Integer c = 128, d = 128;
        long rounded = Math.round(-2.5);
        double half = 7 / 2 * 2.0;
        char next = 'a' + 1;
        System.out.println((a == b) + " " + (c == d) + " " + c.equals(d) + " " + rounded + " " + half + " " + next);
    }
}
