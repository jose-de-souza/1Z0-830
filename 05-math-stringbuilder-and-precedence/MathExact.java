/** Shows the Math methods that report overflow and the ones that round division downwards. */
public class MathExact {
    public static void main(String[] args) {
        System.out.println(Integer.MAX_VALUE + 1);
        try {
            System.out.println(Math.addExact(Integer.MAX_VALUE, 1));
        } catch (ArithmeticException e) {
            System.out.println("addExact: " + e.getMessage());
        }
        try {
            System.out.println(Math.toIntExact(3_000_000_000L));
        } catch (ArithmeticException e) {
            System.out.println("toIntExact: " + e.getMessage());
        }
        System.out.println(Math.abs(Integer.MIN_VALUE));

        System.out.println(-7 / 2 + " " + Math.floorDiv(-7, 2) + " " + Math.ceilDiv(7, 2));
        System.out.println(-7 % 2 + " " + Math.floorMod(-7, 2));
        System.out.println(Math.clamp(15, 0, 10) + " " + Math.clamp(-3, 0, 10) + " " + Math.clamp(7, 0, 10));
    }
}
