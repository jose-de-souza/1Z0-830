// expect: output
// > 200
public class Trap02Fixed {
    abstract static class Fee {
        abstract long cents();
    }

    static class Courier extends Fee {
        long kilometres = 10;

        @Override
        long cents() {
            return 20 * kilometres;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Courier().cents());
    }
}
