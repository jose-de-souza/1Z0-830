// expect: output
// > true 14 7 -2 5 true
public class Q01 {
    public static void main(String[] args) {
        int a = 3;
        int b = 4;
        int c = 5;
        boolean r1 = a + b * c > 20 && c - a == 2 || b % 2 != 0;
        int r2 = a + b << 1;
        int r3 = a | b & c;
        int r4 = c - b - a;
        int r5 = a > b ? a : b > c ? b : c;
        boolean r6 = !(a > b) == b < c;
        System.out.println(r1 + " " + r2 + " " + r3 + " " + r4 + " " + r5 + " " + r6);
    }
}
