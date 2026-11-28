/** Shows widening, narrowing, constant assignment and compound assignment. */
public class Conversions {
    public static void main(String[] args) {
        int quantity = 8;
        long widened = quantity;
        System.out.println("int 8 widened to long: " + widened);

        int exact = 16_777_217;
        float rounded = exact;
        System.out.println("int 16777217 widened to float: " + rounded);

        int large = 130;
        byte narrowed = (byte) large;
        System.out.println("(byte) 130: " + narrowed);

        double price = 3.99;
        int truncated = (int) price;
        System.out.println("(int) 3.99: " + truncated);

        byte fits = 100;
        System.out.println("byte fits = 100 compiles: " + fits);

        byte available = 100;
        available += 30;
        System.out.println("available += 30 on a byte holding 100: " + available);
    }
}
