// expect: does not compile
// message: illegal start of expression
public class Trap08 {
    public static void main(String[] args) {
        private int stock = 5;
        System.out.println(stock);
    }
}
