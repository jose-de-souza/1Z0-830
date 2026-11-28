// expect: does not compile
// message: incompatible types: String cannot be converted to Integer
public class Trap03 {
    public static void main(String[] args) {
        String text = "5";
        Integer number = (Integer) text;
        System.out.println(number + 1);
    }
}
