// expect: does not compile
// message: attempting to assign weaker access privileges; was public
public class Trap03 {
    interface Payable {
        long cents();
    }

    static class Invoice implements Payable {
        long cents() {
            return 1_500;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Invoice().cents());
    }
}
