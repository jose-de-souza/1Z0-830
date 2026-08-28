import java.util.Scanner;

public class TinyCalculator {
    public static void main(String[] arguments) {
        Scanner keyboard = new Scanner(System.in);

        System.out.print("First number: ");
        double first = keyboard.nextDouble();
        System.out.print("Operation (+, -, *, /): ");
        String operation = keyboard.next();
        System.out.print("Second number: ");
        double second = keyboard.nextDouble();

        double answer = switch (operation) {
            case "+" -> first + second;
            case "-" -> first - second;
            case "*" -> first * second;
            case "/" -> first / second;
            default -> Double.NaN;
        };

        System.out.println("Answer: " + answer);
    }
}