/** Shows how a literal decides the type of a value. */
public class Literals {
    public static void main(String[] args) {
        int stock = 8;
        long priceInCents = 12_999L;
        double weight = 0.85;
        float ratio = 0.85F;
        char aisle = 'A';
        boolean active = true;

        System.out.println("int " + stock + ", long " + priceInCents + ", double " + weight
                + ", float " + ratio + ", char " + aisle + ", boolean " + active);

        int binary = 0b1010;
        int octal = 012;
        int hexadecimal = 0xA;
        System.out.println("0b1010, 012 and 0xA are " + binary + ", " + octal + " and " + hexadecimal);

        System.out.println("1_000_000 prints as " + 1_000_000);
        System.out.println("'A' + 1 is the int " + ('A' + 1));
        System.out.println("(char) ('A' + 1) is the char " + (char) ('A' + 1));
    }
}
