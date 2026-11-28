// expect: does not compile
// message: cannot find symbol
// message: variable text
public class Trap05 {
    public static void main(String[] args) {
        Object value = 42;
        if (value instanceof String text) {
            System.out.println(text.length());
        } else {
            System.out.println(text);
        }
    }
}
