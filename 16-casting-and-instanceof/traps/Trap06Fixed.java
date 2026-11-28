// expect: output
// > KB-21
public class Trap06Fixed {
    public static void main(String[] args) {
        Object value = "KB-21";
        String text = "none";
        if (value instanceof String found) {
            text = found;
        }
        System.out.println(text);
    }
}
