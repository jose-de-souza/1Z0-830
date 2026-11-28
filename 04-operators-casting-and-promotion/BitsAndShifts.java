/** Shows the bitwise and shift operators on option flags. */
public class BitsAndShifts {
    public static void main(String[] args) {
        int gift = 1;
        int express = 1 << 1;
        int fragile = 1 << 2;
        int options = gift | fragile;

        System.out.println(options + " " + (options & express) + " " + (options & fragile)
                + " " + (options ^ gift) + " " + ~options);
        System.out.println((8 >> 1) + " " + (-8 >> 1) + " " + (-8 >>> 28) + " " + (1 << 33) + " " + (1L << 33));
        System.out.println((true ^ true) + " " + (true ^ false) + " " + (5 & 3) + " " + (5 | 3) + " " + (5 ^ 3));
    }
}
