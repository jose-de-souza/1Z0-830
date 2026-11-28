// expect: does not compile
// message: bad operand types for binary operator '&'
public class Trap08 {
    public static void main(String[] args) {
        int options = 5;
        int express = 2;
        boolean hasExpress = options & express != 0;
        System.out.println(hasExpress);
    }
}
