/** Shows which operator is applied first when there are no parentheses. */
public class Precedence {
    public static void main(String[] args) {
        int a = 3;
        int b = 4;
        int c = 5;

        System.out.println(a + b * c + " " + (a + b) * c);
        System.out.println(c - b - a + " " + (c - (b - a)));
        System.out.println((a + b << 1) + " " + (a + (b << 1)));
        System.out.println((a | b & c) + " " + ((a | b) & c));
        System.out.println(a + b * c > 20 && c - a == 2 || b % 2 != 0);
        System.out.println(-a * b + " " + -(a * b) + " " + (!(a > b) == b < c));

        int largest = a > b ? a : b > c ? b : c;
        int total = a;
        total += b * c;
        System.out.println(largest + " " + total);
    }
}
