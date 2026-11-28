// expect: does not compile
// message: multi-catch parameter problem may not be assigned
public class Trap07 {
    public static void main(String[] args) {
        try {
            System.out.println(Integer.parseInt("x") / 0);
        } catch (NumberFormatException | ArithmeticException problem) {
            problem = new IllegalStateException("replaced");
            System.out.println(problem.getMessage());
        }
    }
}
