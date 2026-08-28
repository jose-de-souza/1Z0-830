import java.util.Scanner;

public class PersonalHello {
    public static void main(String[] arguments) {
        Scanner keyboard = new Scanner(System.in);

        System.out.print("What is your name? ");
        String name = keyboard.nextLine();

        System.out.println("Hello, " + name + "! Nice to meet you.");
    }
}