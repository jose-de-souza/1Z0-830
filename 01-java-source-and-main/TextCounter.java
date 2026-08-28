import java.util.Scanner;

public class TextCounter {
    public static void main(String[] arguments) {
        Scanner keyboard = new Scanner(System.in);

        System.out.print("Write a short sentence: ");
        String sentence = keyboard.nextLine().trim();

        int characters = sentence.length();
        int words = sentence.isEmpty() ? 0 : sentence.split("\\s+").length;

        System.out.println("Characters: " + characters);
        System.out.println("Words: " + words);
    }
}