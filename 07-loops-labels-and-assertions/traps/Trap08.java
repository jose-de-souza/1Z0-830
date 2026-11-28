// expect: output
// > 0
public class Trap08 {
    public static void main(String[] args) {
        int reserved = 0;
        assert ++reserved > 0;
        System.out.println(reserved);
    }
}
