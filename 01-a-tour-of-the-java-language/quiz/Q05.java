// expect: output
// > 12 ADA LOVELACE 2
public class Q05 {
    public static void main(String[] args) {
        String sentence = "  Ada Lovelace ".trim();
        int characters = sentence.length();
        int words = sentence.isEmpty() ? 0 : sentence.split("\\s+").length;
        System.out.println(characters + " " + sentence.toUpperCase() + " " + words);
    }
}
