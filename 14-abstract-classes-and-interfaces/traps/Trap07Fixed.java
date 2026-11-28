// expect: output
// > fee
public class Trap07Fixed {
    abstract static class Fee {
        abstract long cents();

        final long doubled() {
            return cents() * 2;
        }
    }

    public static void main(String[] args) {
        System.out.println("fee");
    }
}
