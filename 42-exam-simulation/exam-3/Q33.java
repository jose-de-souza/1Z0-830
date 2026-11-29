// objective: Handling Date, Time, Text, Numeric and Boolean Values
// key: B
// expect: output
// > -3 -1 9 16 94 1.0
public class Q33 {
    public static void main(String[] args) {
        int a = -7 / 2;
        int b = -7 % 2;
        int c = 5 & 3 | 8;
        int d = 1 << 3 + 1;
        int x, y;
        x = y = 3;
        x += y++ * 2;
        var e = true ? 1 : 2.0;
        System.out.println(a + " " + b + " " + c + " " + d + " " + x + y + " " + e);
    }
}
