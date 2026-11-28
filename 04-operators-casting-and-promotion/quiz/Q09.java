// expect: output
// > 17
// > -3 -2 2
// > 5
// > 22175
public class Q09 {
    public static void main(String[] args) {
        int a = 17;
        int b = 5;
        System.out.println(a / b * b + a % b);
        System.out.println(-a / b + " " + -a % b + " " + a % -b);
        System.out.println(1 + 2 * 3 - 4 / 2 % 3);
        System.out.println(a + b + "" + a + b);
    }
}
