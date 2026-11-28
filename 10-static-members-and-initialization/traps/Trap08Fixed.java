// expect: output
// > 20
public class Trap08Fixed {
    static final int LIMIT;

    static {
        LIMIT = 20;
    }

    public static void main(String[] args) {
        System.out.println(LIMIT);
    }
}
