// expect: does not compile
// message: Fee is abstract; cannot be instantiated
public class Trap01 {
    abstract static class Fee {
        abstract long cents();
    }

    public static void main(String[] args) {
        Fee fee = new Fee();
        System.out.println(fee.cents());
    }
}
