/** Shows that String methods return new values and never change the receiver. */
public class StringMethods {
    public static void main(String[] args) {
        String name = "  Mechanical Keyboard ";
        String clean = name.strip();

        System.out.println("[" + name + "] has length " + name.length());
        System.out.println("[" + clean + "] has length " + clean.length());

        System.out.println(clean.charAt(0) + " " + clean.charAt(clean.length() - 1));
        System.out.println(clean.indexOf("Key") + " " + clean.indexOf('e') + " " + clean.indexOf("Mouse"));
        System.out.println(clean.substring(11) + " " + clean.substring(0, 10) + " [" + clean.substring(3, 3) + "]");
        System.out.println(clean.toUpperCase().replace(' ', '-') + " " + clean.contains("board"));
        System.out.println("ab".repeat(3) + " " + "".isEmpty() + " " + "  ".isEmpty() + " " + "  ".isBlank());
        System.out.println("apple".compareTo("banana") + " " + "b".compareTo("a") + " " + "Key".equalsIgnoreCase("KEY"));

        clean.toLowerCase();
        System.out.println(clean);
    }
}
