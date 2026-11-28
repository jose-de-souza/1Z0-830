// expect: output
// > 8589934592
public class Trap05Fixed {
    public static void main(String[] args) {
        long flag = 1L << 33;
        System.out.println(flag);
    }
}
