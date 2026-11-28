// expect: does not compile
// message: bad operand types for binary operator '<='
public class Trap03 {
    public static void main(String[] args) {
        int quantity = 5;
        boolean inRange = 1 <= quantity <= 10;
        System.out.println(inRange);
    }
}
