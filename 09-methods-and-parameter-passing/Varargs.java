/** Shows the ways to call a method with a variable number of arguments. */
public class Varargs {
    public static void main(String[] args) {
        System.out.println(total("empty"));
        System.out.println(total("one", 100));
        System.out.println(total("three", 100, 250, 75));
        System.out.println(total("array", new long[] {100, 250}));
    }

    static String total(String label, long... cents) {
        long sum = 0;
        for (long amount : cents) {
            sum += amount;
        }
        return label + ": " + cents.length + " amounts, " + sum + " cents";
    }
}
