// expect: does not compile
// message: interface abstract methods cannot have body
public class Trap08 {
    interface Payable {
        long cents() {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println("payable");
    }
}
