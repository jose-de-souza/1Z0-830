/** Shows unary operators and how far a cast reaches. */
public class UnaryAndCasts {
    public static void main(String[] args) {
        byte level = 10;
        int negated = -level;
        int inverted = ~level;
        boolean closed = !(level > 5);
        System.out.println(negated + " " + inverted + " " + closed);

        double price = 7.9;
        System.out.println((int) price / 2 + " " + (int) (price / 2) + " " + (int) price / 2.0);
        System.out.println((long) 1e10 + " " + (int) 1e10 + " " + (int) Double.NaN + " " + (int) -7.9);
        System.out.println((char) 66 + " " + (int) 'B' + " " + (short) 70_000 + " " + (byte) -129);
    }
}
