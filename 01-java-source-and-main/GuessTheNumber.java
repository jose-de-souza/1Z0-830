import java.util.Random;
import java.util.Scanner;

public class GuessTheNumber {
    public static void main(String[] arguments) {
        Scanner keyboard = new Scanner(System.in);
        Random random = new Random();
        int secret = random.nextInt(10) + 1;
        int guess = 0;

        System.out.println("I chose a number from 1 to 10.");

        while (guess != secret) {
            System.out.print("Your guess: ");
            guess = keyboard.nextInt();

            if (guess < secret) {
                System.out.println("Too low!");
            } else if (guess > secret) {
                System.out.println("Too high!");
            }
        }

        System.out.println("Correct! The number was " + secret + ".");
    }
}