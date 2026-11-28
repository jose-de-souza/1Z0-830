// expect: output
// > 12 18 false
public class Q10 {
    public static void main(String[] args) {
        int x = 5;
        int y = x++ + ++x * 2 - x-- % 3;
        x += y > 15 ? x-- : --x;
        boolean z = x > 10 ^ y > 10 | x == y & false;
        System.out.println(x + " " + y + " " + z);
    }
}
