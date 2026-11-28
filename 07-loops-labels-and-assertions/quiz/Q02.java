// expect: output
// > 5 6 30 1 6 -1
public class Q02 {
    public static void main(String[] args) {
        int a = 5;
        int b = 5;
        int c = 0;
        int d = 0;
        while (a < 5) {
            a++;
            c++;
        }
        do {
            b++;
            d++;
        } while (b < 5);
        int e = 0;
        do {
            e += 2;
        } while (e % 3 != 0);
        int f = 3;
        while (f-- > 0) {
            c += 10;
        }
        System.out.println(a + " " + b + " " + c + " " + d + " " + e + " " + f);
    }
}
