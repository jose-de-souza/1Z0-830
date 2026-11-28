// expect: does not compile
// message: modifier private not allowed here
public class Trap07 {
    public static void main(String[] args) {
        System.out.println(new Helper().name());
    }
}

private class Helper {
    String name() {
        return "helper";
    }
}
