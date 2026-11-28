// expect: output
// > 9 36 4 -5 1 1
public class Q02 {
    public static void main(String[] args) {
        int flags = 0b0110;
        flags |= 1;
        flags &= ~0b0010;
        flags ^= 0b1100;
        System.out.println(flags + " " + (flags << 2) + " " + (flags >> 1) + " " + (-flags >> 1)
                + " " + (-1 >>> 31) + " " + (1 << 32));
    }
}
