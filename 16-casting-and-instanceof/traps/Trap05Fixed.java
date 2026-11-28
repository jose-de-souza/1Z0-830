// expect: output
// > 42
public class Trap05Fixed {
    public static void main(String[] args) {
        Object value = 42;
        if (value instanceof String text) {
            System.out.println(text.length());
        } else {
            System.out.println(value);
        }
    }
}
