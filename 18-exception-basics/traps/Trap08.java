// expect: does not compile
// message: cannot find symbol
// message: variable quantity
public class Trap08 {
    public static void main(String[] args) {
        try {
            int quantity = Integer.parseInt("12");
        } catch (NumberFormatException problem) {
            System.out.println("not a number");
        } finally {
            System.out.println(quantity);
        }
    }
}
