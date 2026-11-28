// expect: does not compile
// message: variable text is already defined in method main
public class Trap06 {
    public static void main(String[] args) {
        Object value = "KB-21";
        String text = "none";
        if (value instanceof String text) {
            System.out.println(text);
        }
    }
}
