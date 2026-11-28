// expect: does not compile
// message: cannot find symbol
// message: variable text
public class Trap09 {
    public static void main(String[] args) {
        Object value = "keyboard";
        if (value instanceof String text || text.isEmpty()) {
            System.out.println("text or empty");
        }
    }
}
