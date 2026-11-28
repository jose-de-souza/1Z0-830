// expect: output
// > -2147483648
// > 2147483648
// > 0 65535 -56
public class Q07 {
    public static void main(String[] args) {
        int big = Integer.MAX_VALUE;
        long a = big + 1;
        long b = big + 1L;
        int c = (int) 3.99 + (int) -3.99;
        int d = (char) -1;
        byte e = (byte) 200;
        System.out.println(a);
        System.out.println(b);
        System.out.println(c + " " + d + " " + e);
    }
}
