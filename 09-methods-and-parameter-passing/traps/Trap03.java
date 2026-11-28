// expect: does not compile
// message: missing return statement
public class Trap03 {
    static int level(int stock) {
        if (stock > 10) {
            return 2;
        } else if (stock > 0) {
            return 1;
        }
    }

    public static void main(String[] args) {
        System.out.println(level(5));
    }
}
