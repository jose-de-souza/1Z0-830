// expect: output
// > 1500
public class Trap03Fixed {
    interface Payable {
        long cents();
    }

    static class Invoice implements Payable {
        public long cents() {
            return 1_500;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Invoice().cents());
    }
}
