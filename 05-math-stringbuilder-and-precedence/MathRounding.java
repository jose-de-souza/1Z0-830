/** Shows the Math methods for rounding and what type each one returns. */
public class MathRounding {
    public static void main(String[] args) {
        long rounded = Math.round(2.5);
        int roundedFloat = Math.round(2.5F);
        double floor = Math.floor(-2.7);
        double ceiling = Math.ceil(-2.7);
        System.out.println(rounded + " " + roundedFloat + " " + floor + " " + ceiling);
        System.out.println(Math.round(-2.5) + " " + Math.round(-2.6) + " " + Math.round(2.4) + " " + (int) 2.9);

        System.out.println(Math.max(3, 7) + " " + Math.min(3, 7.0) + " " + Math.max(3, 7L));
        System.out.println(Math.abs(-5) + " " + Math.abs(-5.5) + " " + Math.pow(2, 10) + " " + Math.sqrt(81));

        double random = Math.random();
        int dice = (int) (Math.random() * 6) + 1;
        System.out.println((random >= 0.0 && random < 1.0) + " " + (dice >= 1 && dice <= 6));
    }
}
