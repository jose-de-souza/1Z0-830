// expect: output
// > 2
public class Trap05 {
    public static void main(String[] args) {
        long flag = 1 << 33;
        System.out.println(flag);
    }
}
