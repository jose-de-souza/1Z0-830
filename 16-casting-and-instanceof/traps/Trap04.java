// expect: does not compile
// message: incompatible types: String cannot be converted to Integer
public class Trap04 {
    public static void main(String[] args) {
        String text = "5";
        System.out.println(text instanceof Integer);
    }
}
