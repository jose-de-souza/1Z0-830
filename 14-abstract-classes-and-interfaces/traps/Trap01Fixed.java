// expect: output
// > 499
public class Trap01Fixed {
    abstract static class Fee {
        abstract long cents();
    }

    static class FlatFee extends Fee {
        @Override
        long cents() {
            return 499;
        }
    }

    public static void main(String[] args) {
        Fee fee = new FlatFee();
        System.out.println(fee.cents());
    }
}
