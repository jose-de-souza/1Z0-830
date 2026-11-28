// expect: does not compile
// message: the switch expression does not cover all possible input values
// message: 1 error
public class Q06 {
    static String level(String zone) {
        return switch (zone) {
            case "LOCAL" -> "same day";
            case "DOMESTIC" -> "ground";
        };
    }

    public static void main(String[] args) {
        System.out.println(level("LOCAL") + " " + level("ABROAD"));
    }
}
