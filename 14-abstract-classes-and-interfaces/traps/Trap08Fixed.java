// expect: output
// > payable
public class Trap08Fixed {
    interface Payable {
        default long cents() {
            return 0;
        }
    }

    public static void main(String[] args) {
        System.out.println("payable");
    }
}
