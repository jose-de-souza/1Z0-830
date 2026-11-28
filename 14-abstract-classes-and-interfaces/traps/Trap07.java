// expect: does not compile
// message: illegal combination of modifiers: abstract and final
public class Trap07 {
    abstract static class Fee {
        abstract final long cents();
    }

    public static void main(String[] args) {
        System.out.println("fee");
    }
}
