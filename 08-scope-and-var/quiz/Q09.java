// expect: does not compile
// message: cannot assign a value to final variable log
// message: 1 error
public class Q09 {
    public static void main(String[] args) {
        int tries = 0;
        final int max;
        if (tries == 0) {
            max = 3;
        } else {
            max = 5;
        }
        final StringBuilder log = new StringBuilder("a");
        log.append("b");
        log = new StringBuilder("c");
        System.out.println(log + " " + max);
    }
}
