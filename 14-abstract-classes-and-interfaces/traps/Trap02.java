// expect: does not compile
// message: Courier is not abstract and does not override abstract method cents() in Fee
public class Trap02 {
    abstract static class Fee {
        abstract long cents();
    }

    static class Courier extends Fee {
        long kilometres = 10;
    }

    public static void main(String[] args) {
        System.out.println(new Courier().kilometres);
    }
}
