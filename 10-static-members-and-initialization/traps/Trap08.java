// expect: does not compile
// message: cannot assign a value to static final variable LIMIT
public class Trap08 {
    static final int LIMIT = 10;

    static {
        LIMIT = 20;
    }

    public static void main(String[] args) {
        System.out.println(LIMIT);
    }
}
