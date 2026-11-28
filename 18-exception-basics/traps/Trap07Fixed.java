// expect: output
// > replaced
public class Trap07Fixed {
    public static void main(String[] args) {
        try {
            System.out.println(Integer.parseInt("x") / 0);
        } catch (NumberFormatException | ArithmeticException problem) {
            RuntimeException replaced = new IllegalStateException("replaced");
            System.out.println(replaced.getMessage());
        }
    }
}
