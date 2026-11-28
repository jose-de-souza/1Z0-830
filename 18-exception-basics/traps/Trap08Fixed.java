// expect: output
// > 12
public class Trap08Fixed {
    public static void main(String[] args) {
        int quantity = 0;
        try {
            quantity = Integer.parseInt("12");
        } catch (NumberFormatException problem) {
            System.out.println("not a number");
        } finally {
            System.out.println(quantity);
        }
    }
}
