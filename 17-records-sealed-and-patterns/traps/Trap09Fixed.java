// expect: output
// > text of 8
public class Trap09Fixed {
    public static void main(String[] args) {
        Object value = "keyboard";
        if (value instanceof String text && !text.isEmpty()) {
            System.out.println("text of " + text.length());
        }
    }
}
