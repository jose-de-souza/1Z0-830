// expect: output
// > 1
public class Trap08Fixed {
    public static void main(String[] args) {
        int reserved = 0;
        reserved++;
        assert reserved > 0;
        System.out.println(reserved);
    }
}
