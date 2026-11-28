// expect: output
// > 42.0 3.5 NaN
public class Q07 {
    static double calculate(double first, String operation, double second) {
        return switch (operation) {
            case "+" -> first + second;
            case "-" -> first - second;
            case "*" -> first * second;
            case "/" -> first / second;
            default -> Double.NaN;
        };
    }

    public static void main(String[] args) {
        System.out.println(calculate(6, "*", 7) + " " + calculate(7, "/", 2) + " " + calculate(1, "?", 1));
    }
}
