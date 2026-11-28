// expect: does not compile
// message: method does not override or implement a method from a supertype
public class Trap07 {
    static class Method {
        String describe(Object detail) {
            return "method " + detail;
        }
    }

    static class Delivery extends Method {
        @Override
        String describe(String detail) {
            return "delivery " + detail;
        }
    }

    public static void main(String[] args) {
        System.out.println(new Delivery().describe("x"));
    }
}
