// expect: does not compile
// message: missing return statement
// message: 1 error
public class Q05 {
    static int level(int stock) {
        if (stock > 10) {
            return 2;
        } else if (stock > 0) {
            return 1;
        } else if (stock <= 0) {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println(level(20) + level(5) + level(0));
    }
}
