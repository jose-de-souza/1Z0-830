import java.util.Scanner;

public class AgeChecker {
    public static void main(String[] arguments) {
        Scanner keyboard = new Scanner(System.in);

        System.out.print("How old are you? ");
        int age = keyboard.nextInt();

        if (age < 18) {
            System.out.println("You are under age.");
        } else {
            System.out.println("You are an adult.");
        }
    }
}