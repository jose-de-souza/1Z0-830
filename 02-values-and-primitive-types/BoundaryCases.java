public class BoundaryCases {

    public static void main(String[] args) {
        System.out.println("Integer.MAX_VALUE + 1 = " + (Integer.MAX_VALUE + 1));
        System.out.println("(byte) 130 = " + (byte) 130);
        System.out.println("1.0 / 0.0 = " + (1.0 / 0.0));
        System.out.println("0.0 / 0.0 = " + (0.0 / 0.0));

        // try and catch are the subject of Unit 16. Here they only let the program
        // report the failure and continue.
        try {
            System.out.println("1 / 0 = " + divideConstantByZero());
        } catch (ArithmeticException failure) {
            System.out.println("1 / 0 compiled, then threw ArithmeticException: " + failure.getMessage());
        }

        int zero = 0;
        try {
            System.out.println("1 / zero = " + (1 / zero));
        } catch (ArithmeticException failure) {
            System.out.println("1 / zero compiled, then threw ArithmeticException: " + failure.getMessage());
        }

        var message = "Java " + 21;
        String text = message; // compiles only because the inferred type of message is String
        System.out.println("var message = \"Java \" + 21 holds the String " + text);
    }

    // javac accepts this division. With -Xlint:all it reports the warning [divzero];
    // the annotation keeps this file compiling when warnings are treated as errors.
    @SuppressWarnings("divzero")
    private static int divideConstantByZero() {
        return 1 / 0;
    }
}
